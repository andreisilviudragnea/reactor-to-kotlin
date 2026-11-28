@file:OptIn(KaAllowAnalysisOnEdt::class)

package io.dragnea.reactor2kotlin.inspection

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.application.runWriteAction
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.util.parentOfType
import io.dragnea.reactor2kotlin.extractPublisherReturningCallsToMethods
import io.dragnea.reactor2kotlin.liftAwait
import io.dragnea.reactor2kotlin.optimizeCode
import io.dragnea.reactor2kotlin.returnsMono
import io.dragnea.reactor2kotlin.wrapInMono
import org.jetbrains.kotlin.analysis.api.permissions.KaAllowAnalysisOnEdt
import org.jetbrains.kotlin.analysis.api.permissions.allowAnalysisOnEdt
import org.jetbrains.kotlin.idea.base.psi.imports.addImport
import org.jetbrains.kotlin.idea.codeinsight.api.classic.inspections.AbstractKotlinInspection
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.namedFunctionVisitor

// TODO: Create Intellij Java inspections which cleanup reactor code
// TODO: Create MonoSwitchIfEmpty inspection
// TODO: Create inspection for AssertJ isEqualToComparingFieldByField() when comparing exceptions
// TODO: Create Reactor Hook for emptiness detection
// TODO: Implement Kotlin flip if condition intention
class ExtractMonoReturningCallsToVariablesInspection : AbstractKotlinInspection() {
    override fun buildVisitor(
        holder: ProblemsHolder,
        isOnTheFly: Boolean,
    ) = namedFunctionVisitor { ktNamedFunction ->
        ktNamedFunction.returnsMono() || return@namedFunctionVisitor

        holder.registerProblem(
            ktNamedFunction.nameIdentifier!!,
            "Function returns Mono",
            ProblemHighlightType.WARNING,
            Fix(),
        )
    }

    class Fix : LocalQuickFix {
        override fun startInWriteAction() = false

        override fun getFamilyName() = "Process function"

        override fun applyFix(
            project: Project,
            descriptor: ProblemDescriptor,
        ) {
            with(descriptor.psiElement.parentOfType<KtNamedFunction>()!!) {
                allowAnalysisOnEdt {
                    runWriteAction {
                        containingKtFile.addImport(FqName("kotlinx.coroutines.async"))
                        containingKtFile.addImport(FqName("kotlinx.coroutines.reactive.awaitSingle"))
                        containingKtFile.addImport(FqName("kotlinx.coroutines.reactive.awaitFirstOrNull"))
                        containingKtFile.addImport(FqName("reactor.util.function.Tuples"))
                    }

                    extractPublisherReturningCallsToMethods()

                    wrapInMono()

                    liftAwait()

                    optimizeCode()
                }
            }

            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
    }
}
