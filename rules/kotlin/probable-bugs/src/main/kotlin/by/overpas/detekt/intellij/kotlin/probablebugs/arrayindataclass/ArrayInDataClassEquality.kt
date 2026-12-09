package by.overpas.detekt.intellij.kotlin.probablebugs.arrayindataclass

import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.projectStructure.KaSourceModule
import org.jetbrains.kotlin.analysis.api.symbols.KaNamedFunctionSymbol
import org.jetbrains.kotlin.config.LanguageFeature
import org.jetbrains.kotlin.psi.KtClass

internal class ArrayInDataClassEquality(
    private val session: KaSession,
    private val klass: KtClass,
) {

    val isValueClassWithCustomEquals: Boolean = klass.isValue() &&
        (session.useSiteModule as? KaSourceModule)
            ?.run { languageVersionSettings.supportsFeature(LanguageFeature.CustomEqualsInValueClasses) } == true

    fun isEquals(function: KaNamedFunctionSymbol): Boolean =
        with(session) {
            val parameterType = function.valueParameters.singleOrNull()?.returnType
            val classType = klass.classSymbol?.defaultType
            val isAnyParameter = parameterType?.run { isAnyType && isMarkedNullable } == true
            val isTypedParameter = isValueClassWithCustomEquals &&
                classType != null &&
                parameterType?.semanticallyEquals(classType) == true
            function.name.asString() == "equals" &&
                function.returnType.isBooleanType &&
                (isAnyParameter || isTypedParameter)
        }
}
