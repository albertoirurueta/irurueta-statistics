/*
 * Copyright (C) 2015 Alberto Irurueta Carro (alberto@irurueta.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.irurueta.statistics;

import org.junit.jupiter.api.Test;

import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests {@link BuildInfo}.
 */
class BuildInfoTest {

    /**
     * Checks that the singleton returns the same instance on every call.
     */
    @Test
    void getInstance_whenCalledTwice_returnsSameInstance() {
        final var info1 = BuildInfo.getInstance();
        final var info2 = BuildInfo.getInstance();

        assertSame(info1, info2);
    }

    /**
     * Checks that optional CI build properties can be read and logged when available.
     */
    @Test
    void getBuildNumber_whenOptionalPropertiesAvailable_logsValues() {
        final var info = BuildInfo.getInstance();

        final var buildNumber = info.getBuildNumber();
        final var commit = info.getCommit();
        final var branch = info.getBranch();

        if (buildNumber != null) {
            Logger.getGlobal().log(Level.INFO, "Build number: {0}", buildNumber);
        }
        if (commit != null) {
            Logger.getGlobal().log(Level.INFO, "Commit: {0}", commit);
        }
        if (branch != null) {
            Logger.getGlobal().log(Level.INFO, "Branch: {0}", branch);
        }
    }

    /**
     * Checks that mandatory build properties are available.
     */
    @Test
    void getBuildTimestamp_whenInstanceCreated_returnsNonNullMandatoryProperties() {
        final var info = BuildInfo.getInstance();

        final var buildTimestamp = info.getBuildTimestamp();
        final var groupId = info.getGroupId();
        final var artifactId = info.getArtifactId();
        final var version = info.getVersion();

        assertNotNull(buildTimestamp);
        assertNotNull(groupId);
        assertNotNull(artifactId);
        assertNotNull(version);

        Logger.getGlobal().log(Level.INFO, "Build timestamp: {0}",
                buildTimestamp);
        Logger.getGlobal().log(Level.INFO, "Group ID: {0}", groupId);
        Logger.getGlobal().log(Level.INFO, "Artifact ID: {0}", artifactId);
        Logger.getGlobal().log(Level.INFO, "Version: {0}", version);
    }
}
