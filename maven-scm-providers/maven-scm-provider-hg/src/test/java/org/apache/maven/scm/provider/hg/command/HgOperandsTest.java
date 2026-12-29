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
package org.apache.maven.scm.provider.hg.command;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.scm.CommandParameter;
import org.apache.maven.scm.CommandParameters;
import org.apache.maven.scm.ScmBranchParameters;
import org.apache.maven.scm.ScmException;
import org.apache.maven.scm.ScmFileSet;
import org.apache.maven.scm.ScmFileStatus;
import org.apache.maven.scm.ScmResult;
import org.apache.maven.scm.ScmTagParameters;
import org.apache.maven.scm.command.blame.BlameScmResult;
import org.apache.maven.scm.provider.hg.HgRepoUtils;
import org.apache.maven.scm.provider.hg.HgUtils;
import org.apache.maven.scm.provider.hg.command.add.HgAddCommand;
import org.apache.maven.scm.provider.hg.command.blame.HgBlameCommand;
import org.apache.maven.scm.provider.hg.command.branch.HgBranchCommand;
import org.apache.maven.scm.provider.hg.command.checkin.HgCheckInCommand;
import org.apache.maven.scm.provider.hg.command.tag.HgTagCommand;
import org.apache.maven.scm.provider.hg.repository.HgScmProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.maven.scm.ScmTestCase.checkSystemCmdPresence;
import static org.apache.maven.scm.provider.hg.HgRepoUtils.WORKING_DIR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Names, file names and messages that start with a dash are operands or option values, not options.
 */
class HgOperandsTest {

    private final HgScmProviderRepository repository = new HgScmProviderRepository(WORKING_DIR.getAbsolutePath());

    @BeforeEach
    void setUp() throws Exception {
        checkSystemCmdPresence(HgRepoUtils.HG_COMMAND_LINE);
        HgRepoUtils.initRepo();
    }

    @Test
    void tagName() throws Exception {
        CommandParameters parameters = new CommandParameters();
        parameters.setString(CommandParameter.TAG_NAME, "-odd");
        parameters.setScmTagParameters(CommandParameter.SCM_TAG_PARAMETERS, new ScmTagParameters("Tag"));

        assertSuccess(new HgTagCommand().execute(repository, new ScmFileSet(WORKING_DIR), parameters));

        assertTrue(hg("tags").stream().anyMatch(line -> line.startsWith("-odd ")));
    }

    @Test
    void branchName() throws Exception {
        CommandParameters parameters = new CommandParameters();
        parameters.setString(CommandParameter.BRANCH_NAME, "-odd");
        parameters.setScmBranchParameters(CommandParameter.SCM_BRANCH_PARAMETERS, new ScmBranchParameters("Branch"));

        assertSuccess(new HgBranchCommand().execute(repository, new ScmFileSet(WORKING_DIR), parameters));

        assertEquals("-odd", HgUtils.getCurrentBranchName(WORKING_DIR));
    }

    @Test
    void fileNameAndMessage() throws Exception {
        File file = new File("--all.txt");
        Files.write(WORKING_DIR.toPath().resolve(file.getPath()), "line".getBytes(StandardCharsets.UTF_8));
        ScmFileSet fileSet = new ScmFileSet(WORKING_DIR, file);
        CommandParameters parameters = new CommandParameters();
        parameters.setString(CommandParameter.MESSAGE, "--cwd=missing");
        parameters.setString(CommandParameter.BINARY, "false");

        assertSuccess(new HgAddCommand().execute(repository, fileSet, parameters));
        assertSuccess(new HgCheckInCommand().execute(repository, fileSet, parameters));

        assertTrue(hg("log", "--limit", "1", "--template", "{desc}\\n").contains("--cwd=missing"));

        parameters.setString(CommandParameter.FILE, file.getPath());
        BlameScmResult blame = (BlameScmResult) new HgBlameCommand().execute(repository, fileSet, parameters);
        assertSuccess(blame);
        assertEquals(1, blame.getLines().size());
    }

    @Test
    void missingMessage() {
        assertThrows(ScmException.class, () -> HgUtils.messageOption(null));
    }

    private static void assertSuccess(ScmResult result) {
        assertTrue(result.isSuccess(), () -> result.getProviderMessage() + result.getCommandOutput());
    }

    private static List<String> hg(String... command) throws ScmException {
        List<String> lines = new ArrayList<>();
        HgConsumer consumer = new HgConsumer() {
            @Override
            public void consumeLine(String line) {
                lines.add(line);
            }

            @Override
            public void doConsume(ScmFileStatus status, String trimmedLine) {
                // every line is collected above
            }
        };
        assertSuccess(HgUtils.execute(consumer, WORKING_DIR, command));
        return lines;
    }
}
