package io.dragnea.reactor2kotlin.inspection

import io.dragnea.reactor2kotlin.QuickFixTestCase

class MonoThenJustInspectionTest : QuickFixTestCase(MonoThenJustInspection(), "monoThenJust", "java", "Mono then just") {
    fun testArgumentIsJust() = checkFix()

    fun testArgumentIsOtherMethodCall() = checkNoFix()

    fun testArgumentIsVariableOfJust() = checkNoFix()

    fun testCallIsNotThen() = checkNoFix()

    fun testReceiverIsFlux() = checkFix()
}
