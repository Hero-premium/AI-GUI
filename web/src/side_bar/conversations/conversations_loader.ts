import {getConversationsFromServer, setConversation} from "./server_wrapper.js";
import {wipeConversation} from "../../message_display/message_displayer.js";
import {loadMessages} from "../../chat_handler/loader.js";
import {getConversationsOl} from "./util.js";

export async function attachConversationsLoader() {
    await loadConversations();
}

async function onSwitch(uuid: string, event: Event) {
    event.preventDefault();
    wipeConversation();
    await setConversation(uuid)
    await loadMessages()
}

async function loadConversations() {
    const list = getConversationsOl();
    if (list == null) return;
    const conversations = await getConversationsFromServer();
    if (conversations == null) return;
    for (const conversation of conversations) {
        const li = document.createElement("li");
        const button = document.createElement("button");
        button.textContent = conversation.title;
        button.className = "conversationButton";
        button.addEventListener("click", (event: Event) => onSwitch(conversation.uuid, event))
        li.appendChild(button);
        list.appendChild(li)
    }
}

export async function reloadConversations() {
    const list = getConversationsOl();
    if (list == null) return;
    list.replaceChildren()
    await loadConversations()
}