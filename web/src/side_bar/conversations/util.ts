import {getElement} from "../../util/util.js";


export function getConversationsOl() {
    return getElement("conversationsList", HTMLOListElement)
}