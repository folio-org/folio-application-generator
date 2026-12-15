package org.folio.app.generator.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationDescriptor {

  /**
   * An application id, generated from name and version.
   */
  private String id;

  /**
   * A name of application.
   */
  private String name;

  /**
   * A version of application.
   */
  private String version;

  /**
   * A description of application.
   */
  private String description;

  /**
   * An application scope: tenant or platform.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private ApplicationScope scope;

  /**
   * A list with modules to be resolved.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<ModuleDefinition> modules;

  /**
   * A list with UI modules to be resolved.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<ModuleDefinition> uiModules;

  /**
   * A list with application dependencies (they are not resolved by plugin).
   */
  private List<Dependency> dependencies;

  /**
   * List with module descriptor.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<Map<String, Object>> moduleDescriptors;

  /**
   * List with UI module descriptors.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<Map<String, Object>> uiModuleDescriptors;

  /**
   * Marks an application whose tenant APIs must run first during entitlement. Defaults to false.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Boolean coreEntitlement;

  /**
   * Sets id field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor id(String id) {
    this.id = id;
    return this;
  }

  /**
   * Sets name field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor name(String name) {
    this.name = name;
    return this;
  }

  /**
   * Sets version field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor version(String version) {
    this.version = version;
    return this;
  }

  /**
   * Sets description field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor description(String description) {
    this.description = description;
    return this;
  }

  /**
   * Sets scope field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor scope(ApplicationScope scope) {
    this.scope = scope;
    return this;
  }

  /**
   * Sets modules field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor modules(List<ModuleDefinition> modules) {
    this.modules = modules;
    return this;
  }

  /**
   * Sets uiModules field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor uiModules(List<ModuleDefinition> uiModules) {
    this.uiModules = uiModules;
    return this;
  }

  /**
   * Sets dependencies field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor dependencies(List<Dependency> dependencies) {
    this.dependencies = dependencies;
    return this;
  }

  /**
   * Sets moduleDescriptors field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor moduleDescriptors(List<Map<String, Object>> moduleDescriptors) {
    this.moduleDescriptors = moduleDescriptors;
    return this;
  }

  /**
   * Sets uiModuleDescriptors field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor uiModuleDescriptors(List<Map<String, Object>> uiModuleDescriptors) {
    this.uiModuleDescriptors = uiModuleDescriptors;
    return this;
  }

  /**
   * Sets coreEntitlement field and returns {@link ApplicationDescriptor}.
   *
   * @return modified {@link ApplicationDescriptor} value
   */
  public ApplicationDescriptor coreEntitlement(Boolean coreEntitlement) {
    this.coreEntitlement = coreEntitlement;
    return this;
  }
}
