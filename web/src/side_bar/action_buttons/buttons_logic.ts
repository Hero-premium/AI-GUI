import {getNewConversationButtons} from "./util.js";
import {newConversation} from "./server_wrapper.js";
import {wipeConversation} from "../../message_display/message_displayer.js";
import {loadMessages} from "../../chat_handler/loader.js";
import {reloadConversations} from "../conversations/conversations_loader.js";

export function attachMainButtons() {
    newConversationButton()
}

function newConversationButton() {
    const newConversationButton = getNewConversationButtons();
    if (newConversationButton == null) return;
    newConversationButton.addEventListener("click", onNewConversationButtonClick)
}

async function onNewConversationButtonClick(event: Event) {
    event.preventDefault()
    wipeConversation()
    await newConversation()
    await loadMessages()
    await reloadConversations()
}