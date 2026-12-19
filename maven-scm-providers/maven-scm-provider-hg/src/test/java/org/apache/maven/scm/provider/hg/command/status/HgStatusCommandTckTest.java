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
package org.apache.maven.scm.provider.hg.command.status;

import org.apache.maven.scm.provider.hg.HgRepoUtils;
import org.apache.maven.scm.tck.command.status.StatusCommandTckTest;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.apache.maven.scm.provider.hg.HgRepoUtils.HG_COMMAND_LINE;

/**
 * @author <a href="mailto:thurner.rupert@ymono.net">thurner rupert</a>
 */
public class HgStatusCommandTckTest extends StatusCommandTckTest {
    @Override
    public String getScmProviderCommand() {
        return HG_COMMAND_LINE;
    }

    public String getScmUrl() throws Exception {
        return HgRepoUtils.getScmUrl();
    }

    public void initRepo() throws Exception {
        HgRepoUtils.initRepo();
    }

    @Override
    @Test
    @Disabled("hg status ignores the file list in ScmFileSet (apache/maven-scm#1467)")
    protected void testStatusWithFilteredFileSet() throws Exception {
        super.testStatusWithFilteredFileSet();
    }
}
