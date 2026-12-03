package io.jenkins.plugins.bitbucketcloud.webhook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hudson.model.FreeStyleProject;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class BitbucketPushTriggerSecretTest {
    @Test
    void constructorDoesNotGenerateSecret() {
        assertEquals("", new BitbucketPushTrigger().getSecretText());
    }

    @Test
    void userProvidedSecretIsNeverOverwritten(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        BitbucketPushTrigger trigger = new BitbucketPushTrigger();
        trigger.setSecretText("  mine ");
        project.addTrigger(trigger);

        trigger.start(project, true);
        trigger.start(project, false);

        assertEquals("mine", trigger.getSecretText());
    }

    @Test
    void secretIsGeneratedOnceWhenMissing(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        BitbucketPushTrigger trigger = new BitbucketPushTrigger();
        project.addTrigger(trigger);

        trigger.start(project, true);
        String generated = trigger.getSecretText();
        trigger.start(project, false);

        assertFalse(generated.isEmpty());
        assertEquals(generated, trigger.getSecretText());
    }

    @Test
    void secretSurvivesConfigRoundTrip(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        BitbucketPushTrigger trigger = new BitbucketPushTrigger();
        project.addTrigger(trigger);
        trigger.start(project, true);
        String generated = trigger.getSecretText();

        project = j.configRoundtrip(project);

        assertEquals(generated, project.getTrigger(BitbucketPushTrigger.class).getSecretText());
    }

    @Test
    void credentialBackedTriggerGetsNoGeneratedSecret(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        BitbucketPushTrigger trigger = new BitbucketPushTrigger();
        trigger.setSecretCredentialsId("cred");
        project.addTrigger(trigger);

        trigger.start(project, true);

        assertTrue(trigger.getSecretText().isEmpty());
    }
}
