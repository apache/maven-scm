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
package org.apache.maven.scm.provider.hg.command.changelog;

import java.util.List;

import org.apache.maven.scm.ChangeSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HgChangeLogConsumerTest {

    private final HgChangeLogConsumer consumer = new HgChangeLogConsumer(null);

    @Test
    void messageWithFieldNames() {
        consume(
                "changeset:   1:9c0c498fa5d9",
                "branch:      default",
                "user:        A <a@example.org>",
                "date:        2026-12-29 11:30:55 +0100",
                "tag:         tip",
                "files:       a b",
                "description:",
                "\tFirst line",
                "",
                "\tchangeset:   9:ffffffffffff",
                "\tuser:        B <b@example.org>",
                "changeset:   0:1111111111aa",
                "user:        C <c@example.org>",
                "description:",
                "\tInitial");

        List<ChangeSet> changes = consumer.getModifications();
        assertEquals(2, changes.size());
        assertEquals("9c0c498fa5d9", changes.get(0).getRevision());
        assertEquals("A <a@example.org>", changes.get(0).getAuthor());
        assertEquals(
                "First linechangeset:   9:ffffffffffffuser:        B <b@example.org>",
                changes.get(0).getComment());
        assertEquals("1111111111aa", changes.get(1).getRevision());
        assertEquals("Initial", changes.get(1).getComment());
    }

    private void consume(String... lines) {
        for (String line : lines) {
            consumer.consumeLine(line);
        }
    }
}
