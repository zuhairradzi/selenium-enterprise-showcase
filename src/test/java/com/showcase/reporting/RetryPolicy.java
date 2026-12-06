package com.showcase.reporting;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

/**
 * Puts InfrastructureRetry on EVERY test (TestNG tests and the Cucumber runner).
 *
 * WHY CENTRAL: the policy is a team decision, not a per-test choice. Nobody adds
 * "retryAnalyzer = ..." to quiet their own flaky test; nobody forgets it either.
 * Registered in META-INF/services/org.testng.ITestNGListener.
 */
public class RetryPolicy implements IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes") // signature fixed by TestNG
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(InfrastructureRetry.class);
    }
}
