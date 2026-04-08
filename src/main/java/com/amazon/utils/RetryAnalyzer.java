package com.amazon.utils;

import com.amazon.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer - Automatically retries failed tests N times.
 *
 * Configured via config.properties: retry.count=1
 *
 * Interview Tip: Mention retry only for infra flakiness (network/timeouts),
 * NOT to mask real bugs. This shows maturity!
 *
 * Usage: @Test(retryAnalyzer = RetryAnalyzer.class)
 *    OR apply globally via RetryListener
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private static final int MAX_RETRY = ConfigReader.getInt("retry.count");

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            log.warn("Retrying test '{}' | Attempt {}/{}",
                    result.getMethod().getMethodName(), retryCount, MAX_RETRY);
            return true;
        }
        return false;
    }
}
