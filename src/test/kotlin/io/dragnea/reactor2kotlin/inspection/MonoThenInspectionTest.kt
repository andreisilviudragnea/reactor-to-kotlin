package io.dragnea.reactor2kotlin.inspection

import io.dragnea.reactor2kotlin.QuickFixTestCase

class MonoThenInspectionTest : QuickFixTestCase(MonoThenInspection(), "monoThen", "java", "Mono then") {
    fun testArgumentIsMethodCall() = checkFix()

    fun testArgumentIsDefer() = checkNoFix()

    fun testArgumentIsVariableOfMethodCall() = checkFix()

    fun testArgumentIsVariableOfDefer() = checkNoFix()

    fun testArgumentIsVariableOfVariable() = checkNoFix()

    fun testArgumentIsParameter() = checkNoFix()

    fun testArgumentIsConditional() = checkNoFix()

    fun testCallIsNotThen() = checkNoFix()

    fun testReceiverIsFlux() = checkFix()
}
