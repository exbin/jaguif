/*
 * Copyright (C) ExBin Project, https://exbin.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.exbin.jaguif.document.text.service;

import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import javax.annotation.concurrent.Immutable;
import javax.swing.JTextArea;

/**
 * Text search service.
 */
@NullMarked
public interface TextSearchService {

    /**
     * Invokes search of the text.
     *
     * @param textArea source text
     * @param findTextParameters search parameter
     * @return search result
     */
    Optional<FoundMatch> findText(JTextArea textArea, FindTextParameters findTextParameters);

    @NullMarked
    public static class FindTextParameters {

        private int startFrom;
        private boolean shallReplace;
        private @Nullable String findText;
        private boolean searchFromStart;
        private @Nullable String replaceText;

        public int getStartFrom() {
            return startFrom;
        }

        public boolean isSearchFromStart() {
            return searchFromStart;
        }

        public String getFindText() {
            return findText;
        }

        public boolean isShallReplace() {
            return shallReplace;
        }

        public Optional<String> getReplaceText() {
            return Optional.ofNullable(replaceText);
        }

        public void setStartFrom(int startFrom) {
            this.startFrom = startFrom;
        }

        public void setShallReplace(boolean shallReplace) {
            this.shallReplace = shallReplace;
        }

        public void setFindText(String findText) {
            this.findText = findText;
        }

        public void setSearchFromStart(boolean searchFromStart) {
            this.searchFromStart = searchFromStart;
        }

        public void setReplaceText(@Nullable String replaceText) {
            this.replaceText = replaceText;
        }
    }

    @Immutable
    public static class FoundMatch {

        private final int from;
        private final int to;

        public FoundMatch(int from, int to) {
            this.from = from;
            this.to = to;
        }

        public int getFrom() {
            return from;
        }

        public int getTo() {
            return to;
        }
    }
}
