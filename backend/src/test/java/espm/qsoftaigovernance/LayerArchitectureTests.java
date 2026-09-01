package espm.qsoftaigovernance;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "espm.qsoftaigovernance",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class LayerArchitectureTests {

    @ArchTest
    static final ArchRule MODULOS_NAO_DEVEM_TER_CICLOS = slices()
            .matching("espm.qsoftaigovernance.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule CAMADAS_DEVEM_RESPEITAR_O_FLUXO = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Interfaces").definedBy("..interfaces..")
            .layer("Application").definedBy("..application..")
            .layer("Domain").definedBy("..domain..")
            .layer("Infrastructure").definedBy("..infrastructure..")
            .whereLayer("Interfaces").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Interfaces", "Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure")
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule CLASSES_DOS_MODULOS_DEVEM_PERTENCER_A_UMA_CAMADA = classes()
            .that().resideInAPackage("espm.qsoftaigovernance.*..")
            .and().doNotHaveSimpleName("package-info")
            .should().resideInAnyPackage(
                    "..interfaces..",
                    "..application..",
                    "..domain..",
                    "..infrastructure.."
            );

    @ArchTest
    static final ArchRule DOMINIO_NAO_DEVE_DEPENDER_DE_CAMADAS_EXTERNAS = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..",
                    "..interfaces..",
                    "..infrastructure..",
                    "org.springframework..",
                    "jakarta.."
            );
}
