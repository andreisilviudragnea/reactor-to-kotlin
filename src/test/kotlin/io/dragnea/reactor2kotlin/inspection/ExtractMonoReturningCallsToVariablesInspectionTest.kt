package io.dragnea.reactor2kotlin.inspection

import com.intellij.refactoring.util.CommonRefactoringUtil.RefactoringErrorHintException
import io.dragnea.reactor2kotlin.QuickFixTestCase
import org.jetbrains.kotlin.utils.KotlinExceptionWithAttachments

class ExtractMonoReturningCallsToVariablesInspectionTest :
    QuickFixTestCase(ExtractMonoReturningCallsToVariablesInspection(), "extractMonoReturningCalls", "kt", "Process function") {
    fun testMap() = checkFix()

    fun testMapWithLabeledReturn() = checkFix()

    fun testUselessElvis() = checkFix()

    fun testFlatMap() = checkFix()

    fun testFlatMapMany() = checkFix()

    fun testFilter() = checkFix()

    fun testFilterWhen() = checkFix()

    fun testSwitchIfEmpty() = checkFix()

    fun testZipWithCombinator() = checkFix()

    fun testZipOfThree() = checkFix()

    fun testThenReturn() = checkFix()

    fun testThen() = checkFix()

    fun testThenEmpty() = checkFix()

    fun testJust() = checkFix()

    fun testJustOrEmpty() = checkFix()

    fun testEmpty() = checkFix()

    fun testDefer() = checkFixFails(KotlinExceptionWithAttachments::class.java, "unexpected 2 declarations")

    fun testOnErrorReturnOfType() = checkFix()

    fun testOnErrorReturn() = checkFix()

    fun testTwoOperators() = checkFix()

    fun testExpressionBody() = checkFix()

    fun testIfInitializer() = checkFix()

    fun testElvisInitializer() = checkFix()

    fun testAliasInitializer() = checkFix()

    fun testAliasOfVar() = checkFix()

    fun testLetInitializer() = checkFixFails(RefactoringErrorHintException::class.java, "Cannot perform refactoring without an expression")

    fun testRunInitializer() = checkFix()

    fun testMonoBuilderInitializer() = checkFix()

    fun testReturnsNotMono() = checkNoFix()
}
