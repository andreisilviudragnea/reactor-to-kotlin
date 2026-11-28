package io.dragnea.reactor2kotlin

import com.intellij.codeInsight.intention.impl.ShowIntentionActionsHandler
import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase
import org.junit.Assert

abstract class QuickFixTestCase(
    private val inspection: LocalInspectionTool,
    private val folder: String,
    private val extension: String,
    private val fixName: String,
) : LightJavaCodeInsightFixtureTestCase() {
    override fun getProjectDescriptor() = ReactorProjectDescriptor

    override fun getTestDataPath() = "src/test/testData/$folder"

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(inspection)
    }

    /**
     * Applies the fix at the caret as the editor does on a writable file. `myFixture.launchAction`
     * makes the file read-only first, and the fixes that do not start in a write action never ask
     * for write access.
     */
    protected fun checkFix() {
        val testName = getTestName(true)
        myFixture.configureByFile("$testName.$extension")
        val fix = myFixture.findSingleIntention(fixName)

        ShowIntentionActionsHandler.chooseActionAndInvoke(myFixture.file, myFixture.editor, fix, fix.text)

        assertSameLinesWithFile("$testDataPath/$testName.after.$extension", myFixture.file.text)
    }

    protected fun checkFixFails(
        expected: Class<out Throwable>,
        expectedMessage: String?,
    ) {
        myFixture.configureByFile("${getTestName(true)}.$extension")
        val fix = myFixture.findSingleIntention(fixName)

        val thrown =
            Assert.assertThrows(expected) {
                ShowIntentionActionsHandler.chooseActionAndInvoke(myFixture.file, myFixture.editor, fix, fix.text)
            }

        assertEquals(expectedMessage, thrown.message)
    }

    protected fun checkNoFix() {
        myFixture.configureByFile("${getTestName(true)}.$extension")

        assertEmpty(myFixture.filterAvailableIntentions(fixName))
    }
}
