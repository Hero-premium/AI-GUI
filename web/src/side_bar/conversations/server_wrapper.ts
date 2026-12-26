import {serverIsReady} from "../../server_util/server_util.js";
import {ConversationMetadata} from "./conversation_metadata.js";

export async function getConversationsFromServer() {
    if (!await serverIsReady()) return;
    try {
        const res = await fetch("/conversation/list");
        if (!res.ok) return console.error("failed to fetch " + res.statusText);
        return await res.json() as Array<ConversationMetadata>;
    } catch (e) {
        console.error(e);
    }
}

export async function setConversation(conversationId: string) {
    if (!await serverIsReady()) return;
    try {
        const res = await fetch("/conversation/set", {
            method: "POST",
            headers: {"Content-Type": "text/plain"},
            body: conversationId,
        });
        if (!res.ok) {
            console.error("failed to fetch " + await res.text());
            console.error("failed to fetch " + res.statusText);
        }
    } catch (e) {
        console.error(e);
    }
}