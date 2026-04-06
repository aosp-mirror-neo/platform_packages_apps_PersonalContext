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

package com.android.personalcontext.systrace

// Next Cookie Id: 55
object SysTraceConstants {
    // CUJ E2E handling
    const val EPHEMERAL_MEMORY_CAPTURE_RPC_HANDLING_LABEL = "ephemeral_memory_capture_rpc_handling"
    const val EPHEMERAL_MEMORY_CAPTURE_RPC_HANDLING_COOKIE = 9
    const val AUTOFILL_REQUEST_RPC_HANDLING_LABEL = "autofill_request_rpc_handling"
    const val AUTOFILL_REQUEST_RPC_HANDLING_COOKIE = 17
    const val NOTIFICATION_REQUEST_RPC_HANDLING_LABEL = "notification_request_rpc_handling"
    const val NOTIFICATION_REQUEST_RPC_HANDLING_COOKIE = 23
    const val DUI_TEMPLATE_DATA_RPC_HANDLING_LABEL = "dui_get_template_data_rpc_handling"
    const val DUI_TEMPLATE_DATA_RPC_HANDLING_COOKIE = 24
    const val DUI_ADDITIONAL_DATA_RPC_HANDLING_LABEL = "dui_get_additional_data_rpc_handling"
    const val DUI_ADDITIONAL_DATA_RPC_HANDLING_COOKIE = 25
    const val AMBIENT_CUE_REQUEST_RPC_HANDLING_LABEL = "ambient_cue_request_rpc_handling"
    const val AMBIENT_CUE_REQUEST_RPC_HANDLING_COOKIE = 40
    const val LIFECYCLE_MANAGEMENT_RPC_HANDLING_LABEL = "lifecycle_management_rpc_handling"
    const val LIFECYCLE_MANAGEMENT_RPC_HANDLING_COOKIE = 41

    // Model related traces
    const val BERT_MODEL_LOADING_LABEL = "bert_model_loading"
    const val BERT_MODEL_LOADING_COOKIE = 5
    const val T5_MODEL_LOADING_LABEL = "t5_model_loading"
    const val T5_MODEL_LOADING_COOKIE = 6
    const val BERT_MODEL_INFERENCE_LABEL = "bert_model_inference"
    const val BERT_MODEL_INFERENCE_COOKIE = 7
    const val T5_MODEL_INFERENCE_LABEL = "t5_model_inference"
    const val T5_MODEL_INFERENCE_COOKIE = 8
    const val GRAPH_SPLIT_T5_MODEL_LOADING_LABEL = "graph_split_t5_model_loading"
    const val GRAPH_SPLIT_T5_MODEL_LOADING_COOKIE = 22
    const val GRAPH_SPLIT_T5_MODEL_INFERENCE_LABEL = "graph_split_t5_model_inference"
    const val GRAPH_SPLIT_T5_MODEL_INFERENCE_COOKIE = 35
    const val EMBEDDING_TRACE_LABEL = "embedding_request"
    const val EMBEDDING_TRACE_COOKIE = 28
    const val NON_LLM_MODEL_INFERENCE_LABEL = "non_llm_model_inference"
    const val NON_LLM_MODEL_INFERENCE_COOKIE = 34

    const val TEXT_CLASSIFICATION_LABEL = "magic_actions_text_classification"
    const val TEXT_CLASSIFICATION_COOKIE = 32
    const val TEXT_CLASSIFICATION_INDIVIDUAL_LABEL = "magic_actions_individual_text_classification"

    const val TEXT_CLASSIFICATION_INDIVIDUAL_COOKIE = 33

    const val DYNAMIC_LANGUAGE_DETECTION_LABEL = "dynamic_language_detection"
    const val DYNAMIC_LANGUAGE_DETECTION_COOKIE = 53

    const val SAFTY_MODEL_INFERENCE_LABEL = "safety_model_inference"
    const val SAFTY_MODEL_INFERENCE_COOKIE = 39

    const val NON_LLM_OUTPUT_SAFETY_MODEL_INFERENCE_LABEL = "non_llm_output_safety_model_inference"
    const val NON_LLM_OUTPUT_SAFETY_MODEL_INFERENCE_COOKIE = 42
    const val TEXT_INPUT_SAFETY_MODEL_INFERENCE_LABEL = "text_input_safety_model_inference"
    const val TEXT_INPUT_SAFETY_MODEL_INFERENCE_COOKIE = 43
    const val TEXT_OUTPUT_SAFETY_MODEL_INFERENCE_LABEL = "text_output_safety_model_inference"
    const val TEXT_OUTPUT_SAFETY_MODEL_INFERENCE_COOKIE = 44
    const val MG_OUTPUT_SAFETY_MODEL_INFERENCE_LABEL = "mg_output_safety_model_inference"
    const val MG_OUTPUT_SAFETY_MODEL_INFERENCE_COOKIE = 45
    const val RG_OUTPUT_SAFETY_MODEL_INFERENCE_LABEL = "rg_output_safety_model_inference"
    const val RG_OUTPUT_SAFETY_MODEL_INFERENCE_COOKIE = 46
    const val OCR_START_PIPELINE_LABEL = "ocr_start_pipeline"
    const val OCR_START_PIPELINE_COOKIE = 47
    const val OCR_CONVERT_BITMAP_LABEL = "ocr_convert_bitmap"
    const val OCR_CONVERT_BITMAP_COOKIE = 48
    const val OCR_RUN_PIPELINE_LABEL = "ocr_run_pipeline"
    const val OCR_RUN_PIPELINE_COOKIE = 49
    const val OCR_RESCALE_BITMAP_LABEL = "ocr_rescale_bitmap"
    const val OCR_RESCALE_BITMAP_COOKIE = 50

    // Ephemeral memory capture details trace
    const val EPHEMERAL_MEMORY_CAPTURE_PREPROCESS_LABEL = "ephemeral_memory_capture_preprocess"
    const val EPHEMERAL_MEMORY_CAPTURE_PREPROCESS_COOKIE = 1
    const val EPHEMERAL_MEMORY_CAPTURE_ENTITY_EXTRACTION_LABEL =
        "ephemeral_memory_capture_entity_extraction"
    const val EPHEMERAL_MEMORY_CAPTURE_ENTITY_EXTRACTION_COOKIE = 2
    const val EPHEMERAL_MEMORY_CAPTURE_POSTPROCESS_SAFETY_CHECK_LABEL =
        "ephemeral_memory_capture_postprocess_safety_check"
    const val EPHEMERAL_MEMORY_CAPTURE_POSTPROCESS_SAFETY_CHECK_COOKIE = 3
    const val EPHEMERAL_MEMORY_CAPTURE_POSTPROCESS_SAVE_TO_DB_LABEL =
        "ephemeral_memory_capture_postprocess_save_to_db"
    const val EPHEMERAL_MEMORY_CAPTURE_POSTPROCESS_SAVE_TO_DB_COOKIE = 4

    // Magic actions related traces
    const val MAGIC_ACTIONS_CLASSIFICATION_LABEL = "magic_actions_classification"
    const val MAGIC_ACTIONS_CLASSIFICATION_COOKIE = 10
    const val MAGIC_ACTIONS_PARAM_EXTRACTION_LABEL = "magic_actions_param_extraction"
    const val MAGIC_ACTIONS_PARAM_EXTRACTION_COOKIE = 11
    const val MAGIC_ACTIONS_ACTION_PARSING_LABEL = "magic_actions_action_parsing"
    const val MAGIC_ACTIONS_ACTION_PARSING_COOKIE = 12
    const val MAGIC_ACTIONS_ACTION_PARSING_TO_ACTION_LABEL =
        "magic_actions_action_parsing_to_action"
    const val MAGIC_ACTIONS_ACTION_PARSING_TO_ACTION_COOKIE = 13
    const val MAGIC_ACTIONS_ACTION_PARSING_TO_ACTION_PARAMS_LABEL =
        "magic_actions_action_parsing_to_action_params"
    const val MAGIC_ACTIONS_ACTION_PARSING_TO_ACTION_PARAMS_COOKIE = 14
    const val MAGIC_ACTIONS_ACTION_ACTIVITY_RESOLVING_LABEL =
        "magic_actions_action_activity_resolving"
    const val MAGIC_ACTIONS_ACTION_ACTIVITY_RESOLVING_COOKIE = 15
    const val MAGIC_ACTIONS_ACTION_PACKAGE_NAME_RESOLVING_LABEL =
        "magic_actions_action_package_name_resolving"
    const val MAGIC_ACTIONS_ACTION_PACKAGE_NAME_RESOLVING_COOKIE = 16
    const val MAGIC_ACTIONS_QUERY_PAYMENT_APP_USAGE_ACTION_LABEL =
        "magic_actions_query_payment_app_usage_action"
    const val MAGIC_ACTIONS_QUERY_PAYMENT_APP_USAGE_ACTION_COOKIE = 38

    // Autofill details trace
    const val AUTOFILL_CHAT_REPLY_GET_CANDIDATES_LABEL = "autofill_chat_reply_get_candidates"
    const val AUTOFILL_CHAT_REPLY_GET_CANDIDATES_COOKIE = 18
    const val AUTOFILL_CHAT_REPLY_WRITE_CANDIDATES_LABEL = "autofill_chat_reply_write_candidates"
    const val AUTOFILL_CHAT_REPLY_WRITE_CANDIDATES_COOKIE = 52
    const val AUTOFILL_SEARCH_SUGGEST_GET_CANDIDATES_LABEL =
        "autofill_search_suggest_get_candidates"
    const val AUTOFILL_SEARCH_SUGGEST_GET_CANDIDATES_COOKIE = 19
    const val AUTOFILL_SEARCH_SUGGEST_WRITE_CANDIDATES_LABEL =
        "autofill_search_suggest_write_candidates"
    const val AUTOFILL_SEARCH_SUGGEST_WRITE_CANDIDATES_COOKIE = 51

    // Memory Search details trace.
    const val APPSEARCH_SESSION_INIT_LABEL = "appsearch_session_init"
    const val APPSEARCH_SESSION_INIT_COOKIE = 20
    const val APPSEARCH_QUERY_LABEL = "appsearch_query"
    const val APPSEARCH_QUERY_COOKIE = 21
    const val APPSEARCH_PUT_DOC_LABEL = "appsearch_put_doc"
    const val APPSEARCH_PUT_DOC_COOKIE = 36
    const val MEMORY_RETRIEVAL_POST_PROCESSING_LABEL = "memory_retrieval_post_processing"
    const val MEMORY_RETRIEVAL_POST_PROCESSING_COOKIE = 30
    const val ENTITY_RETRIEVAL_POST_PROCESSING_LABEL = "entity_retrieval_post_processing"
    const val ENTITY_RETRIEVAL_POST_PROCESSING_COOKIE = 31

    // Memory Generation (Annotator) trace.
    const val L0_GET_ALL_LABEL = "l0_get_all"
    const val L0_GET_ALL_COOKIE = 26
    const val ANNOTATOR_DOCUMENT_SYNC_LABEL = "annotator_document_sync"
    const val ANNOTATOR_DOCUMENT_SYNC_COOKIE = 27
    const val L0_GET_BY_IDS_LABEL = "l0_get_by_ids"
    const val L0_GET_BY_IDS_COOKIE = 29
    const val CALCULATE_PRIORITY_LABEL = "calculate_priority"
    const val CALCULATE_PRIORITY_COOKIE = 37

    // Federated Analytics/Learning related trace
    const val RECALL_CHAT_FA_WRITER_LABEL = "recall_chat_fa_writer"
    const val RECALL_CHAT_FA_WRITER_COOKIE = 51

    // Context  Menu CUJ related trace
    const val CONTEXT_MENU_REQUEST_HANDLING_LABEL = "context_menu_request_rpc_handling"
    const val CONTEXT_MENU_REQUEST_HANDLING_COOKIE = 54
}
