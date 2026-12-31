/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.scm.provider.git.jgit.command.info;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JGitInfoCommandTest {
    @Test
    void detectsShallowHistoryOnlyWhileABoundaryExists(@TempDir Path directory) throws Exception {
        try (Git git = Git.init().setDirectory(directory.toFile()).call()) {
            Repository repository = git.getRepository();
            String head = git.commit()
                    .setAllowEmpty(true)
                    .setAuthor("Test", "test@example.invalid")
                    .setCommitter("Test", "test@example.invalid")
                    .setMessage("Initial commit")
                    .call()
                    .name();

            assertFalse(JGitInfoCommand.isShallowRepository(repository));

            Path shallow = repository.getDirectory().toPath().resolve("shallow");
            Files.write(shallow, (head + "\n").getBytes(StandardCharsets.US_ASCII));
            assertTrue(JGitInfoCommand.isShallowRepository(repository));

            Files.delete(shallow);
            assertFalse(JGitInfoCommand.isShallowRepository(repository));
        }
    }
}
