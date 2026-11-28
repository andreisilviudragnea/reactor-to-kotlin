package io.dragnea.reactor2kotlin

import com.intellij.openapi.application.runWriteAction
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementFactory
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiLocalVariable
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiReferenceExpression
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.analysis.api.types.KaClassType
import org.jetbrains.kotlin.asJava.toLightMethods
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinDeclarationNameValidator
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinNameSuggester
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinNameSuggestionProvider
import org.jetbrains.kotlin.idea.base.psi.replaced
import org.jetbrains.kotlin.idea.codeinsight.utils.ConvertToBlockBodyUtils
import org.jetbrains.kotlin.idea.references.mainReference
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtExpressionWithLabel
import org.jetbrains.kotlin.psi.KtFunction
import org.jetbrains.kotlin.psi.KtFunctionLiteral
import org.jetbrains.kotlin.psi.KtLambdaExpression
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtOperationReferenceExpression
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPsiFactory
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtReturnExpression
import org.jetbrains.kotlin.psi.psiUtil.collectDescendantsOfType
import org.jetbrains.kotlin.psi.psiUtil.getStrictParentOfType
import org.jetbrains.kotlin.psi.psiUtil.referenceExpression
import org.jetbrains.kotlin.utils.addToStdlib.cast
import org.jetbrains.kotlin.utils.addToStdlib.firstIsInstance

internal inline fun <reified T> Any?.castSafelyTo(): T? = this as? T

fun PsiMethod.returnsMono() =
    returnType
        .castSafelyTo<PsiClassType>()
        ?.resolve()
        ?.qualifiedName == "reactor.core.publisher.Mono"

fun KtNamedFunction.returnsMono() =
    toLightMethods()
        .map { it.returnsMono() }
        .all { it }

fun KtNamedFunction.extractPublisherReturningCallsToMethods() {
    convertToBlockBody()

    var collectCallExpressions = collectCallExpressions()
    do {
        collectCallExpressions.first().introduceVariable()
        collectCallExpressions = collectCallExpressions()
    } while (collectCallExpressions.isNotEmpty())
}

private fun KtNamedFunction.convertToBlockBody() {
    if (hasBlockBody()) return

    val convertToBlockBodyContext =
        analyze(this) {
            ConvertToBlockBodyUtils.createContext(this@convertToBlockBody, reformat = false)
        } ?: return

    runWriteAction { ConvertToBlockBodyUtils.convert(this, convertToBlockBodyContext) }
}

private fun KtNamedFunction.collectCallExpressions(): List<KtExpression> =
    collectDescendantsOfType<KtExpression>()
        .asSequence()
        .filter { it !is KtBlockExpression }
        .filter { it !is KtNameReferenceExpression }
        .filter { it !is KtOperationReferenceExpression }
        .filter { it.parent.castSafelyTo<KtQualifiedExpression>()?.selectorExpression != it }
        .filter {
            val parent = it.parent
            !(parent is KtProperty && parent.initializer == it)
        }.filter {
            it.typeFqName() in
                listOf(
                    FqName("reactor.core.publisher.Mono"),
                    FqName("reactor.core.publisher.Flux"),
                )
        }.toList()

private fun KtExpression.typeFqName(): FqName? =
    analyze(this) {
        (expressionType?.lowerBoundIfFlexible() as? KaClassType)?.classId?.asSingleFqName()
    }

val PsiElement.elementFactory: PsiElementFactory get() = JavaPsiFacade.getElementFactory(project)
val PsiElement.ktPsiFactory: KtPsiFactory get() = KtPsiFactory(project)

val PsiMethodCallExpression.firstArgument: PsiExpression get() = argumentList.expressions[0]

fun PsiMethodCallExpression.getNotDeferredArgument(): PsiExpression? {
    if (!isThenCall()) return null

    when (val firstArgument = firstArgument) {
        is PsiMethodCallExpression -> {
            return firstArgument.getCallIfNotDefer()
        }
        is PsiReferenceExpression -> {
            val psiLocalVariable = firstArgument.resolve().castSafelyTo<PsiLocalVariable>() ?: return null
            val psiMethodCallExpression =
                psiLocalVariable.initializer.castSafelyTo<PsiMethodCallExpression>()
                    ?: return null
            return psiMethodCallExpression.getCallIfNotDefer()
        }
        else -> return null
    }
}

fun PsiMethodCallExpression.getThenJustArgument(): PsiExpression? {
    if (!isThenCall()) return null

    return when (val firstArgument = firstArgument) {
        is PsiMethodCallExpression -> {
            if (!firstArgument.isCallTo("public static <T> reactor.core.publisher.Mono<T> just(T data) { return null; }")) {
                return null
            }

            return firstArgument
        }
        else -> null
    }
}

private fun PsiMethodCallExpression.getCallIfNotDefer(): PsiExpression? {
    if (isCallTo(
            "public static <T> reactor.core.publisher.Mono<T> " +
                "defer(java.util.function.Supplier<? extends " +
                "reactor.core.publisher.Mono<? extends T>> supplier) { return null; }",
        )
    ) {
        return null
    }
    return this
}

inline fun <S : PsiElement, reified T : PsiElement> S.process(block: S.(T) -> Boolean) {
    var ts = collectDescendantsOfType<T>()
    while (processedAtLeastOnce(ts, block)) {
        ts = collectDescendantsOfType()
    }
}

inline fun <S, T> S.processedAtLeastOnce(
    ts: List<T>,
    block: S.(T) -> Boolean,
): Boolean {
    ts.forEach { t ->
        if (block(t)) {
            return true
        }
    }
    return false
}

fun KtNamedFunction.processNameReferenceExpressions(block: KtNamedFunction.(KtNameReferenceExpression) -> Boolean) = process(block)

fun KtExpression.introduceVariable(): KtProperty {
    val statement = selfOrParentInBlock()!!
    val ktProperty = ktPsiFactory.createProperty("val ${suggestVariableName()} = $text")

    if (statement == this && !isLambdaResult()) {
        return runWriteAction { replaced(ktProperty) }
    }

    return runWriteAction {
        val ktBlockExpression = statement.parent
        val addedKtProperty = ktBlockExpression.addBefore(ktProperty, statement).cast<KtProperty>()
        ktBlockExpression.addBefore(ktPsiFactory.createNewLine(), statement)
        replace(ktPsiFactory.createExpression(addedKtProperty.name!!))
        addedKtProperty
    }
}

private fun KtExpression.isLambdaResult(): Boolean {
    val ktBlockExpression = parent as? KtBlockExpression ?: return false

    return ktBlockExpression.parent is KtFunctionLiteral && ktBlockExpression.statements.last() == this
}

private fun KtExpression.suggestVariableName(): String {
    val validator =
        KotlinDeclarationNameValidator(
            visibleDeclarationsContext = this,
            checkVisibleDeclarationsContext = true,
            target = KotlinNameSuggestionProvider.ValidatorTarget.VARIABLE,
        )

    return analyze(this) {
        with(KotlinNameSuggester()) { suggestExpressionNames(this@suggestVariableName, validator::validate).first() }
    }
}

inline fun <reified T : PsiElement> T.addToBlock(
    block: KtBlockExpression,
    anchor: PsiElement,
): T = runWriteAction { block.addBefore(this, anchor) }.cast()

fun KtExpression.introduceVariableInBlock(
    block: KtBlockExpression,
    anchor: PsiElement,
): KtProperty = addToBlock(block, anchor).introduceVariable()

fun KtProperty.receiverNameReferenceExpression(): KtNameReferenceExpression =
    initializer
        .cast<KtDotQualifiedExpression>()
        .receiverExpression
        .cast()

fun KtQualifiedExpression.firstLambdaArgument(): KtFunctionLiteral =
    this
        .selectorExpression
        .cast<KtCallExpression>()
        .firstLambdaArgument()

fun KtCallExpression.firstLambdaArgument(): KtFunctionLiteral =
    valueArguments
        .map { it.getArgumentExpression() }
        .firstIsInstance<KtLambdaExpression>()
        .functionLiteral

fun KtProperty.ktFunctionLiteral(): KtFunctionLiteral =
    initializer
        .cast<KtQualifiedExpression>()
        .firstLambdaArgument()

fun KtFunction.processReturnExpressions(block: (KtReturnExpression) -> Unit) {
    collectDescendantsOfType<KtReturnExpression>().forEach {
        if (it.targetFunction() == this) {
            block(it)
        }
    }
}

private fun KtReturnExpression.targetFunction(): PsiElement? {
    val targetLabel = getTargetLabel() ?: return getStrictParentOfType<KtNamedFunction>()

    return when (val labeledElement = targetLabel.mainReference.resolve()) {
        is KtLambdaExpression -> labeledElement.functionLiteral
        else -> labeledElement
    }
}

fun KtExpressionWithLabel.labelString(): String {
    val labelName = getLabelName()
    return if (labelName != null) "@$labelName" else ""
}

fun KtNameReferenceExpression.getKtQualifiedExpressionIsReceiverOf(): KtQualifiedExpression? {
    val ktQualifiedExpression = parent.castSafelyTo<KtQualifiedExpression>() ?: return null
    return if (ktQualifiedExpression.receiverExpression == this) ktQualifiedExpression else null
}

fun KtNameReferenceExpression.getAwaitFirstOrNullCall(): KtCallExpression? {
    val ktQualifiedExpression = getKtQualifiedExpressionIsReceiverOf() ?: return null

    val ktCallExpression = ktQualifiedExpression.selectorExpression.castSafelyTo<KtCallExpression>() ?: return null

    if (ktCallExpression.calleeExpression.cast<KtNameReferenceExpression>().getReferencedName() != "awaitFirstOrNull") {
        return null
    }

    return ktCallExpression
}

fun KtNameReferenceExpression.getAwaitFirstOrNullCallIsReceiverOf(): KtQualifiedExpression? {
    val ktQualifiedExpression = getKtQualifiedExpressionIsReceiverOf() ?: return null

    val ktCallExpression = ktQualifiedExpression.selectorExpression.castSafelyTo<KtCallExpression>() ?: return null

    if (ktCallExpression.calleeExpression.cast<KtNameReferenceExpression>().getReferencedName() != "awaitFirstOrNull") {
        return null
    }

    return ktQualifiedExpression
}

fun KtBinaryExpression.isElvis() = operationToken == KtTokens.ELVIS

fun KtFunctionLiteral.firstParameter(): KtParameter = valueParameters[0]

fun KtExpression.isCallTo(name: String): Boolean {
    val ktNamedFunction =
        this
            .referenceExpression()!!
            .mainReference
            .resolve()
            .castSafelyTo<KtNamedFunction>() ?: return false

    return ktNamedFunction.name == name
}
