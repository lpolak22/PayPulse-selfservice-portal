package com.example.paypulse.core.report

import java.net.URL
import java.util.Collections
import java.util.Enumeration

class ServicesFileClassLoader(private val servicesFile: String) : ClassLoader(null) {

    private val testClassLoader = ServicesFileClassLoader::class.java.classLoader!!

    override fun loadClass(name: String, resolve: Boolean): Class<*> = testClassLoader.loadClass(name)

    override fun getResources(name: String): Enumeration<URL> =
        if (name == "META-INF/services/${ReportFormat::class.java.name}") {
            Collections.enumeration(listOf(testClassLoader.getResource(servicesFile)))
        } else {
            Collections.emptyEnumeration()
        }
}
