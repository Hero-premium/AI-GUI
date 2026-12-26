import {Message} from "./message.js";
import {MessageType} from "./message_type.js";
import {getMessagesDiv} from "./util.js";

let aiBubble: HTMLParagraphElement | null;
let thinkingBubble: HTMLParagraphElement | null;

export function displayMessage(message: Message) {
    if (message == undefined) return console.error("No message, check the json scheme from server!");
    const messageContent = message.message;
    switch (message.messageType) {
        case MessageType.AI:
            displayAIMessage(messageContent)
            break;
        case MessageType.USER:
            displayUserMessage(messageContent)
            break;
        case MessageType.DONE_AI:
            endLine(messageContent)
            break;
        case MessageType.TOOL:
            displayToolsMessage(message.toolName, messageContent)
            break;
        case MessageType.THINKING:
            displayThinking(messageContent)
            break;
        case MessageType.DONE_THINKING:
            endLineOfThinking();
            break;
        case MessageType.ERROR:
            displayErrorMessage(messageContent)
            break;
        case MessageType.INFO:
            displayInfoMessage(messageContent)
            break;
        default:
            console.error("unknown type " + message.messageType + " in message " + messageContent);
    }
}


/**
 * this is to display a message on the screen that was sent by the user
 *
 * @param message the thing to display
 */
export function displayUserMessage(message: string) {
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    const bubble = document.createElement("p")
    bubble.className = "bubble userBubble"
    bubble.textContent = message;
    mainDiv.appendChild(bubble);
}

/**
 * this is to display the tools separately, typically above normal messages in a small box
 *
 * @param toolName the name of the tool sending this reply
 * @param message  the name and the return of the tool
 */
function displayToolsMessage(toolName: string | null, message: string) {
    if (toolName == null) toolName = "unknown";
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    const toolBubble = document.createElement("p");
    toolBubble.className = "bubble toolBubble";
    toolBubble.textContent = toolName + " " + message;
    mainDiv.appendChild(toolBubble);
}

/**
 * this is to display a message on the screen that was sent by the Ai/assistant
 *
 * @param message the thing to display
 */
function displayAIMessage(message: string) {
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    if (aiBubble == null) {
        aiBubble = document.createElement("p");
        aiBubble.className = "bubble aiBubble";
        mainDiv.appendChild(aiBubble);
    }
    aiBubble.textContent = aiBubble.textContent + message;
}

/**
 * this is to display a message on the screen that was sent by the system
 *
 * @param message the thing to display
 */
function displayInfoMessage(message: string) {
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    const systemBubble = document.createElement("p");
    systemBubble.className = "bubble infoBubble";
    systemBubble.textContent = message;
    mainDiv.appendChild(systemBubble);
}

function displayErrorMessage(message: string) {
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    const systemBubble = document.createElement("p");
    systemBubble.className = "bubble errorBubble";
    systemBubble.textContent = message;
    mainDiv.appendChild(systemBubble);
}

/**
 * used alongside streaming mode to indicate the end of a message.
 *
 * @param message a custom message to display
 */
function endLine(message: string) {
    aiBubble = null;
    if (message === "") return;
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    const bubble = document.createElement("p");
    bubble.className = "bubble aiBubble";
    bubble.textContent = message;
    mainDiv.appendChild(bubble);
}

/**
 *
 * @param message the chunk to display in the thinking box.
 */
function displayThinking(message: string) {
    const mainDiv = getMessagesDiv();
    if (mainDiv == null) return;
    if (thinkingBubble == null) {
        thinkingBubble = document.createElement("p");
        thinkingBubble.className = "bubble thinkingBubble";
        mainDiv.appendChild(thinkingBubble);
    }
    thinkingBubble.textContent = thinkingBubble.textContent + message;
}

/**
 * ends the line of thinking so new thinking calls appears on a separate line.
 */
function endLineOfThinking() {
    thinkingBubble = null;
}

export function wipeConversation() {
    const messages = getMessagesDiv()
    if (messages == null) return;
    endLineOfThinking();
    endLine("");
    messages.replaceChildren();
} 

