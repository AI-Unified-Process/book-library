package ai.unified.process.demo.book.library;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class ArchitectureTest {

	// Packages

	public static final String PACKAGE_ROOT = "ai.unified.process.demo.book.library";

	public static final String UI_PACKAGE = "..ui..";

	// Security configuration is the one place outside ..ui.. that may import com.vaadin..
	// (VaadinSecurityConfigurer, AuthenticationContext, LoginForm).
	public static final String SECURITY_PACKAGE = "..security..";

	// Layers

	private static final String UI_LAYER = "UI";

	// Modules

	private static final String CORE_MODULE = "..core..";

	// Feature modules of docs/architecture.md
	private static final String[] FEATURE_MODULES = { "..catalog..", "..loan..", "..member.." };

	private final JavaClasses classes = new ClassFileImporter().importPackages(PACKAGE_ROOT);

	@Test
	void layered_architecture_check() {
		layeredArchitecture().consideringAllDependencies()

			.layer(UI_LAYER)
			.definedBy(UI_PACKAGE)

			.whereLayer(UI_LAYER)
			.mayNotBeAccessedByAnyLayer()

			.check(classes);
	}

	@Test
	void module_check_core_may_not_access_feature_modules() {
		noClasses().that()
			.resideInAPackage(CORE_MODULE)
			.should()
			.accessClassesThat()
			.resideInAnyPackage(FEATURE_MODULES)
			.check(classes);
	}

	@Test
	void verify_that_only_the_ui_layer_is_using_vaadin() {
		noClasses().that()
			.resideOutsideOfPackages(UI_PACKAGE, SECURITY_PACKAGE)
			.should()
			.accessClassesThat()
			.resideInAnyPackage("com.vaadin..")
			.check(classes);
	}

	@Test
	void feature_ui_does_not_use_the_ui_of_another_feature() {
		for (String feature : List.of("catalog", "loan", "member")) {
			noClasses().that()
				.resideInAPackage(".." + feature + ".ui..")
				.should()
				.dependOnClassesThat()
				.resideInAnyPackage(Stream.of("catalog", "loan", "member")
					.filter(other -> !other.equals(feature))
					.map(other -> ".." + other + ".ui..")
					.toArray(String[]::new))
				.because("architecture.md, Rules 1: a view reaches another feature "
						+ "only through its domain service (NFR-010, ADR-002)")
				// member has no ui package until UC-007 Manage Members is built
				.allowEmptyShould(true)
				.check(classes);
		}
	}

}
