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
package org.apache.maven.scm.provider.hg;

import org.apache.commons.lang3.StringUtils;
import org.apache.maven.scm.provider.hg.command.HgCommandConstants;
import org.codehaus.plexus.util.cli.Commandline;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HgUtilsTest {

    @Test
    void testNullWorkingDirectory() throws Exception {
        Commandline cmd = HgUtils.buildCmd(null, new String[] {});
        assertNull(cmd.getWorkingDirectory());
    }

    @Test
    void testCryptPassword() throws Exception {
        Commandline cmdHttps = HgUtils.buildCmd(
                null, new String[] {HgCommandConstants.PUSH_CMD, null, "https://username:password@example.com/foobar"});
        Commandline cmd = new Commandline(HgUtils.maskPassword(cmdHttps));

        String[] shellArgs = cmd.getShell().getShellArgs();
        // Watch it: Shell would return null, whereas BourneShell would return an empty array
        if (shellArgs != null && shellArgs.length > 0) {
            // [/C, hg push https://username:*****@example.com/foobar]
            // [/X, /C, hg push https://username:*****@example.com/foobar]
            assertEquals(
                    "https://username:*****@example.com/foobar",
                    StringUtils.split(cmd.getArguments()[shellArgs.length])[2]);
        } else {
            assertEquals("https://username:*****@example.com/foobar", cmd.getArguments()[3]);
        }
    }

    @Test
    void testCommandLineTextHasNoPassword() throws Exception {
        for (String user : new String[] {"username", "username@example.org"}) {
            for (String password : new String[] {"password", "pass-word", "p%40ss!", "p@ss"}) {
                String url = "https://" + user + ":" + password + "@example.com/a";
                String text = HgUtils.buildCmd(null, new String[] {HgCommandConstants.PUSH_CMD, url})
                        .toString();

                assertTrue(text.contains("https://" + user + ":*****@example.com/a"), text);
            }
        }
    }

    @Test
    void testUrlWithoutPasswordIsUnchanged() throws Exception {
        for (String url : new String[] {"https://example.com:8080/a@b", "ssh://username@example.com/a"}) {
            String text = HgUtils.maskPassword(HgUtils.buildCmd(null, new String[] {HgCommandConstants.PUSH_CMD, url}));

            assertTrue(text.contains(url), text);
        }
    }
}
