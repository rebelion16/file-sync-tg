package com.gallerysync.tg.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TelegramResponse<T>(
    @SerializedName("ok") val ok: Boolean,
    @SerializedName("result") val result: T?,
    @SerializedName("description") val description: String?
)

data class BotInfoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("is_bot") val isBot: Boolean,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("username") val username: String?,
    @SerializedName("can_join_groups") val canJoinGroups: Boolean?,
    @SerializedName("can_read_all_group_messages") val canReadAllGroupMessages: Boolean?,
    @SerializedName("supports_inline_queries") val supportsInlineQueries: Boolean?
)

data class MessageDto(
    @SerializedName("message_id") val messageId: Long,
    @SerializedName("date") val date: Long,
    @SerializedName("chat") val chat: ChatDto?
)

data class ChatDto(
    @SerializedName("id") val id: Long,
    @SerializedName("type") val type: String,
    @SerializedName("title") val title: String?,
    @SerializedName("username") val username: String?
)
