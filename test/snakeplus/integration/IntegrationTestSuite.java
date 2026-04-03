package snakeplus.integration;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Aggregated integration test suite.
 *
 * This suite explicitly lists all ITC test classes and serves as a
 * single entry point for CI and grading tools.
 *
 * Disabled tests are still included in their class with @Disabled annotation,
 * but can be enabled by removing that annotation in the respective class.
 */
@Suite
@SelectClasses({
    SignUpFlowTest.class,
    LoginFlowTest.class,
    InvalidLoginFlowTest.class,
    GameSetupFlowTest.class,
    GameOverDataFlowTest.class,
    PlayerHistoryFlowTest.class,
    AdminHistoryFlowTest.class,
    DBFailureFlowTest.class
})
public class IntegrationTestSuite {
}
