package org.folio.app.generator.service;

import static org.apache.commons.lang3.StringUtils.defaultIfBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.folio.app.generator.model.types.ModuleType.BE;
import static org.folio.app.generator.model.types.ModuleType.UI;
import static org.folio.app.generator.utils.PluginUtils.emptyIfNull;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.folio.app.generator.model.ApplicationDescriptor;
import org.folio.app.generator.model.ApplicationDescriptorTemplate;
import org.folio.app.generator.model.Dependency;
import org.folio.app.generator.model.ModuleDefinition;
import org.folio.app.generator.model.types.ErrorCategory;
import org.folio.app.generator.model.types.ModuleType;
import org.folio.app.generator.service.exceptions.ApplicationGeneratorException;
import org.folio.app.generator.utils.PluginConfig;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationDescriptorService {
  private static final List<String> CORE_MODULES = List.of("mod-users-keycloak", "mod-roles-keycloak", "mod-scheduler");

  private final Log log;
  private final MavenProject mavenProject;
  private final PluginConfig pluginParameters;
  private final ModuleDescriptorService moduleDescriptorService;
  private final ModuleVersionService moduleVersionService;

  /**
   * Creates {@link ApplicationDescriptor} based on template and project metadata.
   *
   * @param template - application descriptor template {@link ApplicationDescriptorTemplate}
   * @return created {@link ApplicationDescriptor} with all fields.
   */
  public ApplicationDescriptor create(ApplicationDescriptorTemplate template) throws ApplicationGeneratorException {
    var name = template.getName();
    var version = template.getVersion();
    var baseAppDescriptor = name == null && version == null ? buildDescriptor() : buildDescriptor(template);

    var resolvedModules = resolveConstraints(template.getModules(), BE);
    var resolvedUiModules = resolveConstraints(template.getUiModules(), UI);

    var modules = convertToArtifacts(resolvedModules);
    var uiModules = convertToArtifacts(resolvedUiModules);

    var modulesLoadResult = moduleDescriptorService.loadModules(BE, modules);
    var uiModulesLoadResult = moduleDescriptorService.loadModules(UI, uiModules);

    baseAppDescriptor
      .description(defaultIfBlank(template.getDescription(), mavenProject.getDescription()))
      .scope(template.getScope())
      .modules(modulesLoadResult.artifacts())
      .uiModules(uiModulesLoadResult.artifacts())
      .dependencies(stripPreRelease(template.getDependencies()))
      .coreEntitlement(template.getCoreEntitlement());

    warnIfCoreEntitlementMissing(template);

    if (pluginParameters.isModuleUrlsOnly()) {
      baseAppDescriptor
        .moduleDescriptors(List.of())
        .uiModuleDescriptors(List.of());
    } else {
      baseAppDescriptor
        .moduleDescriptors(modulesLoadResult.descriptors())
        .uiModuleDescriptors(uiModulesLoadResult.descriptors());
      clearModuleUrls(baseAppDescriptor.getModules());
      clearModuleUrls(baseAppDescriptor.getUiModules());
    }

    if (isModulesNotExist(template)) {
      baseAppDescriptor.modules(null).uiModules(null).moduleDescriptors(null).uiModuleDescriptors(null);
    }
    return baseAppDescriptor;
  }

  private boolean isModulesNotExist(ApplicationDescriptorTemplate template) {
    return emptyIfNull(template.getModules()).isEmpty() && emptyIfNull(template.getUiModules()).isEmpty();
  }

  private void warnIfCoreEntitlementMissing(ApplicationDescriptorTemplate template) {
    if (Boolean.TRUE.equals(template.getCoreEntitlement())) {
      return;
    }
    var present = emptyIfNull(template.getModules()).stream()
      .map(Dependency::getName)
      .filter(CORE_MODULES::contains)
      .toList();
    if (!present.isEmpty()) {
      log.warn("Application contains " + present + " but 'coreEntitlement' is not set to true");
    }
  }

  private List<Dependency> resolveConstraints(List<Dependency> dependencies, ModuleType type)
      throws ApplicationGeneratorException {
    return moduleVersionService.resolveModulesConstraints(emptyIfNull(dependencies), type);
  }

  private ApplicationDescriptor buildDescriptor() {
    var applicationDescriptor = new ApplicationDescriptor();
    var name = mavenProject.getName();
    var version = getVersionWithBuildNumber(mavenProject.getVersion());

    applicationDescriptor.setId(name + "-" + version);
    applicationDescriptor.setName(name);
    applicationDescriptor.setVersion(version);

    return applicationDescriptor;
  }

  private ApplicationDescriptor buildDescriptor(ApplicationDescriptorTemplate template)
      throws ApplicationGeneratorException {
    var name = template.getName();
    var version = getVersionWithBuildNumber(template.getVersion());

    var applicationDescriptor = new ApplicationDescriptor();
    applicationDescriptor.setName(name);
    applicationDescriptor.setVersion(version);

    var generatedId = name + "-" + template.getVersion();
    if (template.getId() != null && !generatedId.equals(template.getId())) {
      throw new ApplicationGeneratorException("Invalid application id provided in template",
        ErrorCategory.CONFIGURATION_ERROR);
    }

    applicationDescriptor.setId(name + "-" + version);
    return applicationDescriptor;
  }

  private List<ModuleDefinition> convertToArtifacts(List<Dependency> dependencies) {
    return emptyIfNull(dependencies).stream()
      .map(this::toArtifact)
      .toList();
  }

  private ModuleDefinition toArtifact(Dependency dependency) {
    var name = dependency.getName();
    var version = dependency.getVersion();
    return new ModuleDefinition().id(name + "-" + version).name(name).version(version);
  }

  private String getVersionWithBuildNumber(String version) {
    var buildNumber = pluginParameters.getBuildNumber();
    return version.endsWith("SNAPSHOT") && isNotBlank(buildNumber) ? version + "." + buildNumber : version;
  }

  private void clearModuleUrls(List<ModuleDefinition> modules) {
    emptyIfNull(modules).forEach(md -> md.setUrl(null));
  }

  private List<Dependency> stripPreRelease(List<Dependency> dependencies) {
    return emptyIfNull(dependencies).stream()
      .map(dep -> Dependency.builder()
        .name(dep.getName())
        .version(dep.getVersion())
        .optional(dep.getOptional())
        .build())
      .toList();
  }
}
