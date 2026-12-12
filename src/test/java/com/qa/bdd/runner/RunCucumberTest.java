package com.qa.bdd.runner;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Point d'entrée JUnit 5 pour Maven Surefire.
 * Utilise @SelectPackages("features") (recommandé par Cucumber 7 / JUnit Platform 1.14)
 * pour découvrir tous les fichiers .feature dans src/test/resources/features sans avertissement.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class RunCucumberTest {
}