package com.speckit.hello.ci;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

/** Parses the workflow files and asserts action SHA pinning (C-01) and the wrapper checksum (C-03). */
class CiWorkflowTest {

    private static final Path WORKFLOW = Path.of(".github/workflows/ci.yml");

    @SuppressWarnings("unchecked")
    private static Map<String, Object> workflow() throws IOException {
        return new Yaml().load(Files.readString(WORKFLOW));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> steps() throws IOException {
        Map<String, Object> jobs = (Map<String, Object>) workflow().get("jobs");
        return jobs.values().stream()
                .flatMap(j -> ((List<Map<String, Object>>) ((Map<String, Object>) j).get("steps")).stream())
                .toList();
    }

    @Test
    @DisplayName("AC-001-3-1 workflow triggers on push and pull_request and runs gradlew build")
    @SuppressWarnings("unchecked")
    void AC_001_3_1_workflow_triggersOnPushAndPullRequest_andRunsGradleBuild() throws IOException {
        Map<String, Object> wf = workflow();
        // YAML 1.1 parses the key "on" as boolean true
        Map<String, Object> on = (Map<String, Object>) (wf.containsKey("on") ? wf.get("on") : wf.get(Boolean.TRUE));
        assertTrue(on.containsKey("push"));
        assertTrue(on.containsKey("pull_request"));
        assertFalse(on.containsKey("pull_request_target"));
        assertEquals(Map.of("contents", "read"), wf.get("permissions"));
        assertTrue(steps().stream().anyMatch(s -> "./gradlew build".equals(s.get("run"))));
        assertTrue(steps().stream().anyMatch(s -> String.valueOf(s.get("uses")).startsWith("gradle/actions/wrapper-validation")));
    }

    @Test
    @DisplayName("AC-001-3-1 dependabot covers github-actions and gradle")
    void AC_001_3_1_dependabotListsBothEcosystems() throws IOException {
        String text = Files.readString(Path.of(".github/dependabot.yml"));
        assertTrue(text.contains("\"github-actions\""));
        assertTrue(text.contains("\"gradle\""));
    }

    @Test
    @DisplayName("AC-001-3-2 workflow has no continue-on-error so failures fail the job")
    @SuppressWarnings("unchecked")
    void AC_001_3_2_workflow_hasNoContinueOnError_soFailuresFailTheJob() throws IOException {
        Map<String, Object> jobs = (Map<String, Object>) workflow().get("jobs");
        for (Object job : jobs.values()) {
            assertFalse(((Map<String, Object>) job).containsKey("continue-on-error"));
        }
        for (Map<String, Object> step : steps()) {
            assertFalse(step.containsKey("continue-on-error"));
            assertFalse(String.valueOf(step.get("run")).contains("|| true"));
        }
    }

    @Test
    @DisplayName("AC-001-3-1 every action is pinned to a full commit SHA")
    void AC_001_3_1_everyActionIsPinnedToFullCommitSha() throws IOException {
        List<Map<String, Object>> uses = steps().stream().filter(s -> s.containsKey("uses")).toList();
        assertFalse(uses.isEmpty());
        for (Map<String, Object> step : uses) {
            assertTrue(String.valueOf(step.get("uses")).matches("[\\w./-]+@[0-9a-f]{40}"), "not SHA pinned: " + step.get("uses"));
        }
    }

    @Test
    @DisplayName("AC-001-3-1 gradle wrapper distribution has a pinned checksum")
    void AC_001_3_1_wrapperDistributionChecksumIsPinned() throws IOException {
        String props = Files.readString(Path.of("gradle/wrapper/gradle-wrapper.properties"));
        assertTrue(props.matches("(?s).*distributionSha256Sum=[0-9a-f]{64}.*"));
        assertTrue(Files.exists(Path.of("gradlew")));
    }
}
