package io.dragnea.reactor2kotlin.inspection

import io.dragnea.reactor2kotlin.QuickFixTestCase

class InlineRunCallWithoutReturnsInspectionTest :
    QuickFixTestCase(InlineRunCallWithoutReturnsInspection(), "inlineRunCallWithoutReturns", "kt", "Inline run call without returns") {
    fun testInitializerWithOneStatement() = checkFix()

    fun testInitializerWithStatements() = checkFix()

    fun testInitializerRedeclaringName() = checkFix()

    fun testStatement() = checkFix()

    fun testNonLocalReturn() = checkFix()

    fun testLabeledReturn() = checkNoFix()

    fun testArgument() = checkFixFails(NullPointerException::class.java, null)

    fun testReceiverRun() = checkFixFails(NullPointerException::class.java, null)

    fun testLet() = checkNoFix()
}
