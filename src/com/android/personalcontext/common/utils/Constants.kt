/*
 * Copyright (C) 2025 The Android Open Source Project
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

package com.android.personalcontext.common.utils

object Constants {
    /** Package name of the Android system server, e.g. it's where the AppSearch indexer lives. */
    const val SYSTEM_PACKAGE_NAME = "android"
    const val GMSCORE_PKG_NAME = "com.google.android.gms"
    const val PERSONAL_CONTEXT_PKG_NAME = "com.android.personalcontext"
    const val PERSONAL_CONTEXT_APPSEARCH_DB_NAME = "personal_context_db"
    const val PERSONAL_CONTEXT_APPSEARCH_CONTEXT_NAME = "ANDROID_CONTEXT_ENGINE"
    const val MEMORY_GENERATION_TAG = "MEMORY_GENERATION"
    const val MESSAGE_SCHEMA = "Message"
    const val EMAIL_MESSAGE_SCHEMA = "EmailMessage"

    const val PERSONAL_INFO_DEEPLINK_PREFIX = "https://accounts.google.com/AccountChooser?Email="
    const val PERSONAL_INFO_DEEPLINK_SUFFIX = "&continue=https://myaccount.google.com/personal-info"

    const val MESSAGES_DEEPLINK_URL = "https://messages.google.com/conversation"
    const val MESSAGES_MESSAGE_ID_EXTRA_KEY = "message_id"
    const val MESSAGES_CONVERSATION_ID_EXTRA_KEY = "conversation_id"
    const val MESSAGE_NAMESPACE = "Message"

    // Message V2 AppSearch config.
    const val MESSAGE_PKG_NAME = "com.google.android.apps.messaging"
    const val MESSAGE_DB_NAME = "google_messages_app_search_platform_db"
    const val CONVERSATION_NAMESPACE = "Conversation"
    const val PARTICIPANT_NAMESPACE = "Participant"
    const val PARTICIPANT_SCHEMA = "Participant"
    const val CONVERSATION_SCHEMA = "Conversation"

    // Contacts
    const val CONTACTS_DB_NAME = "contacts"
    const val CONTACTS_SCHEMA = "builtin:Person"

    // DeviceConfig
    const val DEVICE_CONFIG_NAMESPACE = "personal_context"
    const val DEVICE_CONFIG_AUTOFILL_PROTOTYPE_ENABLED = "autofill_prototype_enabled"
    const val DEVICE_CONFIG_AUTOFILL_ENABLE_UNDERSTANDER_SERVICE =
        "autofill_enable_understander_service"

    // Constants of AppSearch Legacy Icing data.
    // Shim Legacy Icing data now share the same namespace, but different schema names.
    const val LEGACY_ICING_NAMESPACE = "legacy_icing"
    const val LEGACY_ICING_DB_NAME = "legacyIcingGlobalDb"

    /**
     * Returns whether an L1 memory is preloaded with specified L0 data. These preloaded L1 memory
     * will not be dropped during memory sync. These L1 memory's source ids should be prefixed with
     * PRELOAD_L0_ID_, and should also have their linked L0 data preloaded with the corresponding id
     * and source type.
     *
     * This is a workaround to test retrieval CUJs without running MG.
     */
    fun isPreloadWithL0(sourceDataId: String): Boolean = sourceDataId.startsWith("PRELOAD_L0_ID_")
}
