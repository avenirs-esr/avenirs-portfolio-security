package fr.avenirsesr.portfolio.security.accesscontrol.domain.model.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.EPermission;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.EPermissionGroup;
import fr.avenirsesr.portfolio.common.security.accesscontrol.domain.model.enums.ERole;
import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ERoleTest {

  @Nested
  class GivenTheRoleCatalog {

    @BeforeEach
    void setupGiven() {
      BddLogger.given("the ERole catalog");
    }

    @Nested
    class WhenInspectingEachRole {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("inspecting each role");
      }

      @ParameterizedTest
      @EnumSource(ERole.class)
      void thenItsPermissionsShouldBeImmutable(ERole role) {
        BddLogger.then("its flattened permissions set should be immutable");

        Set<EPermission> permissions = role.permissions();

        assertThrows(
            UnsupportedOperationException.class,
            () -> permissions.add(EPermission.PERM_PROFILE_READ_OWN));
      }

      @ParameterizedTest
      @EnumSource(ERole.class)
      void thenItsPermissionsShouldContainNoDuplicateAcrossDirectAndGroups(ERole role) {
        BddLogger.then("direct permissions and group permissions should not overlap");

        long expectedSize =
            role.directPermissions().size()
                + role.permissionGroups().stream()
                    .mapToLong(group -> group.permissions().size())
                    .sum()
                + role.includedRoles().stream()
                    .mapToLong(included -> included.permissions().size())
                    .sum();

        assertThat(role.permissions()).hasSize((int) expectedSize);
      }
    }

    @Nested
    class WhenFlatteningRoleStudent {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("flattening ROLE_STUDENT direct permissions and groups");
      }

      @Test
      void thenItShouldExposeTheExactExpectedPermissionSet() {
        BddLogger.then("it should expose exactly the expected permission set");

        assertThat(ERole.ROLE_STUDENT.permissions())
            .containsExactlyInAnyOrder(
                EPermission.PERM_PROFILE_READ_OWN,
                EPermission.PERM_PROFILE_UPDATE_OWN,
                EPermission.PERM_TRACE_CREATE_OWN,
                EPermission.PERM_TRACE_LIST_OWN,
                EPermission.PERM_TRACE_UPDATE_OWN,
                EPermission.PERM_TRACE_DELETE_OWN,
                EPermission.PERM_COMPETENCY_READ,
                EPermission.PERM_EXTERNAL_SKILL_READ,
                EPermission.PERM_DECLARED_ACTIVITY_LIST_OWN,
                EPermission.PERM_DECLARED_ACTIVITY_UPDATE_OWN,
                EPermission.PERM_DECLARED_ACTIVITY_DELETE_OWN,
                EPermission.PERM_DECLARED_SKILL_LIST_OWN,
                EPermission.PERM_DECLARED_SKILL_CREATE_OWN,
                EPermission.PERM_DECLARED_SKILL_UPDATE_OWN,
                EPermission.PERM_DECLARED_SKILL_DELETE_OWN,
                EPermission.PERM_DECLARED_EXPERIENCE_LIST_OWN,
                EPermission.PERM_DECLARED_EXPERIENCE_CREATE_OWN,
                EPermission.PERM_DECLARED_EXPERIENCE_UPDATE_OWN,
                EPermission.PERM_DECLARED_EXPERIENCE_DELETE_OWN,
                EPermission.PERM_ASSOCIATION_MANAGE,
                EPermission.PERM_DECLARED_PROGRAM_LIST_OWN,
                EPermission.PERM_DECLARED_PROGRAM_CREATE_OWN,
                EPermission.PERM_DECLARED_PROGRAM_UPDATE_OWN,
                EPermission.PERM_DECLARED_PROGRAM_DELETE_OWN,
                EPermission.PERM_SELF_KNOWLEDGE_LIST_OWN,
                EPermission.PERM_SELF_KNOWLEDGE_CREATE_OWN,
                EPermission.PERM_SELF_KNOWLEDGE_UPDATE_OWN,
                EPermission.PERM_SELF_KNOWLEDGE_DELETE_OWN,
                EPermission.PERM_NOTIFICATION_READ_OWN,
                EPermission.PERM_NOTIFICATION_UPDATE_OWN,
                EPermission.PERM_ACTIVITY_CATALOG_READ_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_REGISTER_OWN,
                EPermission.PERM_ACTIVITY_READ_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_DOCUMENT_DOWNLOAD_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_DOCUMENT_READ_CONTEXTUAL,
                EPermission.PERM_EMPLOYMENT_KIT_READ_OWN,
                EPermission.PERM_KIT_DOWNLOAD_MEDIA_OWN,
                EPermission.PERM_FEEDBACK_REQUEST_CREATE_OWN,
                EPermission.PERM_FEEDBACK_RECEIVED_READ_OWN,
                EPermission.PERM_ADDITIONAL_SKILL_CONFIG_READ,
                EPermission.PERM_TRACE_CONFIG_READ,
                EPermission.PERM_TOOL_READ);
      }
    }

    @Nested
    class WhenFlatteningRoleStaff {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("flattening ROLE_STAFF direct permissions and groups");
      }

      @Test
      void thenItShouldExposeTheExactExpectedPermissionSet() {
        BddLogger.then("it should expose exactly the expected permission set");

        assertThat(ERole.ROLE_STAFF.permissions())
            .containsExactlyInAnyOrder(
                EPermission.PERM_PROFILE_READ_OWN,
                EPermission.PERM_PROFILE_UPDATE_OWN,
                EPermission.PERM_TRACE_READ_CONTEXTUAL,
                EPermission.PERM_TRACE_DOWNLOAD_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_CREATE,
                EPermission.PERM_ACTIVITY_UPDATE,
                EPermission.PERM_ACTIVITY_DELETE,
                EPermission.PERM_NOTIFICATION_READ_OWN,
                EPermission.PERM_NOTIFICATION_UPDATE_OWN,
                EPermission.PERM_ACTIVITY_CATALOG_READ_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_READ_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_DOCUMENT_READ_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_DOCUMENT_DOWNLOAD_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_LIBRARY_STAFF_READ,
                EPermission.PERM_ACTIVITY_PUBLISHED_UPDATE_CONTEXTUAL,
                EPermission.PERM_ACTIVITY_DUPLICATE,
                EPermission.PERM_FEEDBACK_REQUEST_READ_ASSIGNED_CONTEXTUAL,
                EPermission.PERM_FEEDBACK_REQUEST_RESPOND_ASSIGNED_CONTEXTUAL,
                EPermission.PERM_FEEDBACK_HISTORY_READ_CONTEXTUAL,
                EPermission.PERM_FEEDBACK_DASHBOARD_READ_CONTEXTUAL);
      }
    }

    @Nested
    class WhenFlatteningRoleSuperAdmin {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("flattening ROLE_SUPER_ADMIN groups (no direct permissions)");
      }

      @Test
      void thenItShouldExposeTheExactExpectedPermissionSet() {
        BddLogger.then("it should expose exactly the expected permission set");

        assertThat(ERole.ROLE_SUPER_ADMIN.permissions())
            .containsExactlyInAnyOrder(
                EPermission.PERM_PRIMARY_ESTABLISHMENT_READ,
                EPermission.PERM_PRIMARY_ESTABLISHMENT_CREATE,
                EPermission.PERM_PRIMARY_ESTABLISHMENT_UPDATE,
                EPermission.PERM_PRIMARY_ESTABLISHMENT_DELETE,
                EPermission.PERM_SECONDARY_ESTABLISHMENT_READ,
                EPermission.PERM_SECONDARY_ESTABLISHMENT_CREATE,
                EPermission.PERM_SECONDARY_ESTABLISHMENT_UPDATE,
                EPermission.PERM_SECONDARY_ESTABLISHMENT_DELETE,
                EPermission.PERM_GROUP_READ,
                EPermission.PERM_GROUP_IMPORT,
                EPermission.PERM_GROUP_CREATE,
                EPermission.PERM_GROUP_UPDATE,
                EPermission.PERM_GROUP_DELETE,
                EPermission.PERM_ACTIVITY_CREATE,
                EPermission.PERM_ACTIVITY_UPDATE,
                EPermission.PERM_ACTIVITY_DELETE,
                EPermission.PERM_RBAC_READ,
                EPermission.PERM_RBAC_ASSIGN,
                EPermission.PERM_RBAC_REVOKE,
                EPermission.PERM_RBAC_MANAGE,
                EPermission.PERM_ADDITIONAL_SKILL_CONFIG_READ,
                EPermission.PERM_ADDITIONAL_SKILL_CONFIG_UPDATE,
                EPermission.PERM_INSTITUTION_CONFIG_READ,
                EPermission.PERM_TRACE_CONFIG_READ,
                EPermission.PERM_TRACE_CONFIG_UPDATE,
                EPermission.PERM_WEBSITE_CONTENT_CONFIG_READ,
                EPermission.PERM_WEBSITE_CONTENT_CONFIG_UPDATE,
                EPermission.PERM_CGU_UPDATE,
                EPermission.PERM_EXTERNAL_USER_READ,
                EPermission.PERM_EXTERNAL_USER_IMPORT,
                EPermission.PERM_EXTERNAL_USER_UPDATE,
                EPermission.PERM_EXTERNAL_USER_DELETE,
                EPermission.PERM_EXTERNAL_USER_AFFILIATION_IMPORT,
                EPermission.PERM_EXTERNAL_SKILL_READ,
                EPermission.PERM_SEEDER_RESET,
                EPermission.PERM_ACTIVITY_ADMIN_MANAGEMENT,
                EPermission.PERM_TOOL_LOCAL_MANAGEMENT,
                EPermission.PERM_TOOL_NATIONAL_MANAGEMENT,
                EPermission.PERM_STATISTIC_EVENT_RECORD,
                EPermission.PERM_STATISTIC_EVENT_READ,
                EPermission.PERM_STATISTIC_SOURCE_READ);
      }
    }

    @Nested
    class WhenComparingViewerAndManagerRoles {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("comparing each viewer role with the manager role of the same domain");
      }

      @ParameterizedTest
      @CsvSource({
        "ROLE_ESTABLISHMENT_VIEWER,ROLE_ESTABLISHMENT_MANAGER",
        "ROLE_GROUP_VIEWER,ROLE_GROUP_MANAGER",
        "ROLE_EXTERNAL_USER_VIEWER,ROLE_EXTERNAL_USER_MANAGER",
        "ROLE_CONFIG_VIEWER,ROLE_CONFIG_MANAGER",
        "ROLE_RBAC_AUDITOR,ROLE_RBAC_ADMIN"
      })
      void thenTheViewerShouldBeAStrictSubsetOfTheManager(ERole viewer, ERole manager) {
        BddLogger.then("the viewer permissions should be a strict subset of the manager's");

        assertThat(manager.permissions()).containsAll(viewer.permissions());
        assertThat(manager.permissions().size()).isGreaterThan(viewer.permissions().size());
      }
    }

    @Nested
    class WhenFlatteningProfileRoles {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("flattening the profile roles");
      }

      @Test
      void thenAdminShouldBeComposedOfTheEstablishmentGroupExternalUserAndExternalSkillManagers() {
        BddLogger.then("ROLE_ADMIN should include exactly the four domain managers");

        assertThat(ERole.ROLE_ADMIN.includedRoles())
            .containsExactlyInAnyOrder(
                ERole.ROLE_ESTABLISHMENT_MANAGER,
                ERole.ROLE_GROUP_MANAGER,
                ERole.ROLE_EXTERNAL_USER_MANAGER,
                ERole.ROLE_EXTERNAL_SKILL_MANAGER,
                ERole.ROLE_LOCAL_TOOL_MANAGER);
      }
    }

    @Nested
    class WhenCheckingRbacAdministrationPermissions {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("checking which roles carry RBAC administration permissions");
      }

      @Test
      void thenOnlySuperAdminShouldHaveThem() {
        BddLogger.then("ROLE_SUPER_ADMIN should have all four, and no other role should have any");

        assertThat(ERole.ROLE_SUPER_ADMIN.permissions())
            .contains(
                EPermission.PERM_RBAC_READ,
                EPermission.PERM_RBAC_ASSIGN,
                EPermission.PERM_RBAC_REVOKE,
                EPermission.PERM_RBAC_MANAGE);

        assertThat(ERole.ROLE_STUDENT.permissions())
            .noneMatch(permission -> permission.name().startsWith("PERM_RBAC_"));
        assertThat(ERole.ROLE_STAFF.permissions())
            .noneMatch(permission -> permission.name().startsWith("PERM_RBAC_"));
      }
    }

    @Nested
    class WhenARoleDeclaresAPermissionBothDirectlyAndViaAGroup {

      @BeforeEach
      void setupWhen() {
        BddLogger.when("a role declares a permission both directly and via a group");
      }

      @Test
      void thenFlatteningShouldFailExplicitly() throws NoSuchMethodException {
        BddLogger.then("flattening should fail explicitly instead of silently deduplicating");

        Method flatten = ERole.class.getDeclaredMethod("flatten", Set.class, Set.class, Set.class);
        flatten.setAccessible(true);

        InvocationTargetException thrown =
            assertThrows(
                InvocationTargetException.class,
                () ->
                    flatten.invoke(
                        null,
                        Set.of(),
                        Set.of(EPermission.PERM_GROUP_READ),
                        Set.of(EPermissionGroup.GROUP_MANAGEMENT)));

        assertThat(thrown.getCause()).isInstanceOf(IllegalStateException.class);
      }
    }
  }
}
