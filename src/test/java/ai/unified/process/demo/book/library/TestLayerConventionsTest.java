package ai.unified.process.demo.book.library;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.vaadin.browserless.SpringBrowserlessTest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * The suffix of a test class decides the phase it runs in: Surefire runs {@code *Test} in
 * {@code ./mvnw test}, Failsafe runs {@code *IT} in {@code ./mvnw verify}.
 */
@AnalyzeClasses(packages = "ai.unified.process.demo.book.library")
class TestLayerConventionsTest {

	@ArchTest
	static final ArchRule browserlessTestsAreNotNamedIT = noClasses().that()
		.areAssignableTo(SpringBrowserlessTest.class)
		.should()
		.haveSimpleNameEndingWith("IT")
		.because("docs/architecture/stack.md: Surefire runs *Test: a browserless test named *IT "
				+ "is skipped by ./mvnw test and runs in the wrong phase");

}
