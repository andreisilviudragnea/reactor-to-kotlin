package io.dragnea.reactor2kotlin

import com.intellij.psi.search.LocalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.analysis.api.symbols.KaFunctionSymbol
import org.jetbrains.kotlin.analysis.api.symbols.KaVariableSymbol
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinDeclarationNameValidator
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinNameSuggestionProvider
import org.jetbrains.kotlin.idea.references.mainReference
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPsiUtil
import org.jetbrains.kotlin.psi.psiUtil.getStrictParentOfType

/**
 * Copied from [org.jetbrains.kotlin.idea.inspections.UnnecessaryVariableInspection]
 */
private fun KtProperty.isExactCopy(): Boolean {
    val enclosingElement = KtPsiUtil.getEnclosingElementForLocalDeclaration(this) ?: return false
    val initializer = initializer ?: return false

    if (!isVar && initializer is KtNameReferenceExpression && typeReference == null) {
        val initializerVariable = initializer.resolveToLocalVal() ?: return false

        val copyName = initializerVariable.name!!
        if (ReferencesSearch.search(this, LocalSearchScope(enclosingElement)).findFirst() == null) return false

        val containingDeclaration = getStrictParentOfType<KtDeclaration>()
        if (containingDeclaration != null) {
            val validator =
                KotlinDeclarationNameValidator(
                    visibleDeclarationsContext = this,
                    checkVisibleDeclarationsContext = true,
                    target = KotlinNameSuggestionProvider.ValidatorTarget.VARIABLE,
                    excludedDeclarations = listOf(initializerVariable),
                )
            if (!validator.validate(copyName)) return false
        }
        return true
    }
    return false
}

private fun KtNameReferenceExpression.resolveToLocalVal(): KtDeclaration? =
    analyze(this) {
        val variableSymbol = mainReference.resolveToSymbol() as? KaVariableSymbol ?: return@analyze null
        if (!variableSymbol.isVal) return@analyze null
        if (variableSymbol.containingSymbol !is KaFunctionSymbol) return@analyze null
        variableSymbol.psi as? KtDeclaration
    }

fun KtNamedFunction.inlineExactCopiesOfVariables() =
    process<KtNamedFunction, KtProperty> {
        if (!it.isExactCopy()) {
            return@process false
        }

        it.inlineWithoutPrompt()
        true
    }
