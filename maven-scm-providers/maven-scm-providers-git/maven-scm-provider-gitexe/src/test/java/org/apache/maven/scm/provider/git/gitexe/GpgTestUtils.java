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
package org.apache.maven.scm.provider.git.gitexe;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import org.codehaus.plexus.util.cli.CommandLineException;
import org.codehaus.plexus.util.cli.CommandLineUtils;
import org.codehaus.plexus.util.cli.Commandline;
import org.codehaus.plexus.util.cli.StreamConsumer;

public class GpgTestUtils {

    public static final String JOHN_DOE_KEY_LONG_ID = "821EAC9D0567A97F";
    public static final String JOHN_DOE_SECRET_KEY_RESOURCE_NAME = "/gpg/john-doe-secret-key.asc";
    public static final String BINARY_NAME = "gpg";

    /**
     * Returns the environment that points GPG, and Git when it signs, at the given home directory,
     * so that tests never read or change the keyring of the user running the build.
     *
     * @param gnupgHome the GPG home directory to use
     * @return the environment variables to pass to the GPG or Git process
     */
    public static Map<String, String> environment(Path gnupgHome) {
        String home = gnupgHome.toAbsolutePath().toString();
        // the MSYS gpg of Git for Windows takes "C:\\..." for a relative path
        if (home.indexOf(':') == 1 && isMsysGpg()) {
            home = "/" + home.substring(0, 1).toLowerCase(Locale.ROOT)
                    + home.substring(2).replace('\\', '/');
        }
        return Collections.singletonMap("GNUPGHOME", home);
    }

    private static boolean isMsysGpg() {
        Commandline commandLine = new Commandline(BINARY_NAME);
        commandLine.createArg().setValue("--version");
        CommandLineUtils.StringStreamConsumer stdout = new CommandLineUtils.StringStreamConsumer();
        try {
            CommandLineUtils.executeCommandLine(commandLine, stdout, stdout);
        } catch (CommandLineException e) {
            return false;
        }
        return stdout.getOutput().contains("Home: /");
    }

    private static Commandline createCommandline(String executable, Path gnupgHome) {
        Commandline commandLine = new Commandline(executable);
        environment(gnupgHome).forEach(commandLine::addEnvironment);
        return commandLine;
    }

    private static void execute(Commandline commandLine) throws CommandLineException {
        int exitCode = CommandLineUtils.executeCommandLine(
                commandLine,
                new StreamConsumer() {
                    @Override
                    public void consumeLine(String line) {
                        // Handle output from the command if needed
                        System.out.println(line);
                    }
                },
                new StreamConsumer() {
                    @Override
                    public void consumeLine(String line) {
                        // Handle error output from the command if needed
                        System.err.println(line);
                    }
                });
        if (exitCode != 0) {
            throw new CommandLineException("GPG command failed with exit code: " + exitCode);
        }
    }

    /**
     * Imports a PGP key from a resource file into the keyring in the given home directory.
     *
     * @param gnupgHome the GPG home directory holding the keyring
     * @param pgpKeyResourceName the name of the resource containing the PGP key
     * @throws IOException if an I/O error occurs while reading the resource
     */
    public static void importKey(Path gnupgHome, String pgpKeyResourceName) throws IOException {
        Path tmpFile = Files.createTempFile("gpg-secret-key", ".key");
        try (InputStream input = GpgTestUtils.class.getResourceAsStream(pgpKeyResourceName)) {
            if (input == null) {
                throw new IOException("Secret GPG file not found: " + pgpKeyResourceName);
            }
            Files.copy(input, tmpFile, StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Commandline cmdLine = createCommandline(BINARY_NAME, gnupgHome);
            cmdLine.createArg().setValue("--batch");
            cmdLine.createArg().setValue("--import");
            cmdLine.createArg().setFile(tmpFile.toFile());
            execute(cmdLine);
        } catch (CommandLineException e) {
            throw new IOException("Importing key failed", e);
        } finally {
            Files.delete(tmpFile);
        }
    }

    /**
     * Stops the GPG agent started for the given home directory and removes its socket directory, so that
     * neither outlives the test. Failures are printed and do not fail the test, as {@code gpgconf} may be
     * missing.
     *
     * @param gnupgHome the GPG home directory whose agent to stop
     */
    public static void stopAgent(Path gnupgHome) {
        runGpgconf(gnupgHome, "--kill", "gpg-agent");
        runGpgconf(gnupgHome, "--remove-socketdir");
    }

    private static void runGpgconf(Path gnupgHome, String... args) {
        Commandline cmdLine = createCommandline("gpgconf", gnupgHome);
        cmdLine.addArguments(args);
        try {
            execute(cmdLine);
        } catch (CommandLineException e) {
            System.err.println("gpgconf " + String.join(" ", args) + " failed: " + e.getMessage());
        }
    }
}
