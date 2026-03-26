/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.personalcontext.autofill.common

import android.content.ComponentName
import com.android.personalcontext.autofill.proto.ContentSelector

/** Utility class to match for a list [ContentSelector]. */
object ContentSelectorUtils {

    /**
     * Check whether a list of content selectors contains a given target slot.
     *
     * @param contentSelectorList the list to be searched through, which defined in the supported
     *   sources in a given scenario in the [CandidateProviderConfig].
     * @param targetSlot the target slot from the autofill request.
     * @return true if the target slot is included in the list.
     */
    fun matchContentSelector(
        contentSelectorList: List<ContentSelector>,
        targetSlot: ContentSelector,
    ): Boolean = ContentSelectorMatcher(contentSelectorList).includes(targetSlot)

    /** Efficient match for sets of ContentSelectors */
    class ContentSelectorMatcher(contentSelectors: Collection<ContentSelector>) {
        // For selectors where only package is specified
        private val matchingPackages: Set<String>

        // For selectors where only <package, activity> is specified
        private val matchingComponents: Set<ComponentName>

        // For selectors where only <package, resource id> is specified. The set stores the pairs of
        // <resource id, package name>.
        private val matchingResourceAndPackages: Set<Pair<String, String>>

        // For selectors where <package, activity, resource id> is specified. The set stores the
        // pairs
        // of <resource id, component name>.
        private val matchingResourceAndComponents: Set<Pair<String, ComponentName>>

        /** Returns if `ContentSelector` matches any of the provided contentSelectors. */
        fun includes(item: ContentSelector): Boolean {
            if (matchingPackages.contains(item.packageName)) {
                return true
            }

            val component = item.toComponentName()
            if (matchingComponents.contains(component)) {
                return true
            }
            return if (!item.hasResourceId()) {
                false
            } else {
                (matchingResourceAndComponents.contains(Pair(item.resourceId, component)) ||
                    matchingResourceAndPackages.contains(Pair(item.resourceId, item.packageName)))
            }
        }

        init {
            /*
             * Allows matching of selectors that contain package, package+activity, package+resourceId, or
             * package+activity+resourceId.
             *
             * The size of the rule sets is reduced by trimming unneeded rules.
             * If there's a rule for (p) then no need for (p, r) or (p, c) rule.
             *
             * This approach requires that sets are checked in the same order (p, c, p&r, c&r).
             */
            matchingPackages =
                contentSelectors
                    .filter { selector: ContentSelector ->
                        !selector.hasResourceId() && !selector.hasActivityName()
                    }
                    .map { obj: ContentSelector -> obj.packageName }
                    .toSet()
            matchingComponents =
                contentSelectors
                    .filter { selector: ContentSelector ->
                        (!selector.hasResourceId() &&
                            selector.hasActivityName() &&
                            !matchingPackages.contains(selector.packageName))
                    }
                    .map { obj: ContentSelector -> obj.toComponentName() }
                    .toSet()
            matchingResourceAndPackages =
                contentSelectors
                    .filter { selector: ContentSelector ->
                        (selector.hasResourceId() &&
                            !selector.hasActivityName() &&
                            !matchingPackages.contains(selector.packageName))
                    }
                    .map { selector: ContentSelector ->
                        val resourceAndPackage: Pair<String, String> =
                            Pair(selector.resourceId, selector.packageName)
                        resourceAndPackage
                    }
                    .toSet()
            matchingResourceAndComponents =
                contentSelectors
                    .filter { selector: ContentSelector ->
                        (selector.hasResourceId() &&
                            selector.hasActivityName() &&
                            !matchingPackages.contains(selector.packageName) &&
                            !matchingComponents.contains(selector.toComponentName()) &&
                            !matchingResourceAndPackages.contains(
                                Pair(selector.resourceId, selector.packageName)
                            ))
                    }
                    .map { selector: ContentSelector ->
                        val resourceComponent: Pair<String, ComponentName> =
                            Pair(selector.resourceId, selector.toComponentName())
                        resourceComponent
                    }
                    .toSet()
        }
    }

    private fun ContentSelector.toComponentName(): ComponentName {
        return ComponentName(packageName, if (hasActivityName()) activityName else "")
    }
}
