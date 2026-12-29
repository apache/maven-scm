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
package org.apache.maven.scm.provider.git.gitexe.command;

import java.io.File;

import org.apache.maven.scm.ScmBranch;
import org.apache.maven.scm.ScmRevision;
import org.apache.maven.scm.ScmVersion;
import org.apache.maven.scm.provider.git.gitexe.command.branch.GitBranchCommand;
import org.apache.maven.scm.provider.git.gitexe.command.changelog.GitChangeLogCommand;
import org.apache.maven.scm.provider.git.gitexe.command.checkout.GitCheckOutCommand;
import org.apache.maven.scm.provider.git.gitexe.command.diff.GitDiffCommand;
import org.apache.maven.scm.provider.git.gitexe.command.untag.GitUntagCommand;
import org.apache.maven.scm.provider.git.gitexe.command.update.GitUpdateCommand;
import org.apache.maven.scm.provider.git.repository.GitScmProviderRepository;
import org.codehaus.plexus.util.cli.Commandline;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * URLs and the names of revisions, branches and tags are one argument each, and never an option.
 */
class GitOperandsTest {

    private static final File DIR = new File("target");

    private static final String NAME = "-odd";

    @Test
    void updateKeepsSpaces() throws Exception {
        GitScmProviderRepository repository = new GitScmProviderRepository("file:///my work/repo");

        Commandline cl = GitUpdateCommand.createCommandLine(repository, DIR, new ScmBranch("main"));

        assertArrayEquals(new String[] {"pull", repository.getFetchUrl(), "main"}, cl.getArguments());
    }

    @Test
    void namesStartingWithDashAreRejected() throws Exception {
        GitScmProviderRepository repository = new GitScmProviderRepository("http://example.com/repo");
        ScmBranch branch = new ScmBranch(NAME);
        ScmVersion revision = new ScmRevision(NAME);

        assertRejected(() -> GitBranchCommand.createCommandLine(repository, DIR, NAME));
        assertRejected(() -> GitCheckOutCommand.createCommandLine(repository, DIR, revision));
        assertRejected(() -> GitDiffCommand.createCommandLine(DIR, revision, null, false));
        assertRejected(() -> GitDiffCommand.createCommandLine(DIR, null, revision, false));
        assertRejected(() -> GitUntagCommand.createCommandLine(repository, DIR, NAME));
        assertRejected(() -> GitUpdateCommand.createCommandLine(repository, DIR, branch));
        assertRejected(() -> GitUpdateCommand.createLatestRevisionCommandLine(repository, DIR, branch));
        assertRejected(() -> GitChangeLogCommand.createCommandLine(repository, DIR, branch, null, null, null, null));
        assertRejected(() -> GitChangeLogCommand.createCommandLine(repository, DIR, null, null, null, revision, null));
    }

    private static void assertRejected(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }
}
