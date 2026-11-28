package io.dragnea.reactor2kotlin

import com.intellij.openapi.module.Module
import com.intellij.openapi.projectRoots.JavaSdk
import com.intellij.openapi.roots.ContentEntry
import com.intellij.openapi.roots.ModifiableRootModel
import com.intellij.testFramework.PsiTestUtil
import com.intellij.testFramework.fixtures.DefaultLightProjectDescriptor
import java.io.File

object ReactorProjectDescriptor : DefaultLightProjectDescriptor({
    JavaSdk.getInstance().createJdk("test-jdk", System.getProperty("java.home"), false)
}) {
    override fun configureModule(
        module: Module,
        model: ModifiableRootModel,
        contentEntry: ContentEntry,
    ) {
        super.configureModule(module, model, contentEntry)

        System
            .getProperty("reactor2kotlin.testProjectLibraries")
            .split(File.pathSeparator)
            .map(::File)
            .forEach { PsiTestUtil.addLibrary(model, it.name, it.parent, it.name) }
    }
}
