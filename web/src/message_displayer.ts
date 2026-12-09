import {Message} from "./message.js";
import {MessageType} from "./message_type.js";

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
            endLineOfThinking()
            break;
        case MessageType.SYSTEM:
            displaySystemMessage(messageContent)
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
function displayUserMessage(message: string) {
}

/**
 * this is to display the tools separately, typically above normal messages in a small box
 *
 * @param toolName the name of the tool sending this reply
 * @param message  the name and the return of the tool
 */
function displayToolsMessage(toolName: string | null, message: string) {
    if (toolName == null) toolName = "unknown";
}

/**
 * this is to display a message on the screen that was sent by the Ai/assistant
 *
 * @param message the thing to display
 */
function displayAIMessage(message: string) {
}

/**
 * this is to display a message on the screen that was sent by the system
 *
 * @param message the thing to display
 */
function displaySystemMessage(message: string) {
}

/**
 * used alongside streaming mode to indicate the end of a message.
 *
 * @param message a custom message to display
 */
function endLine(message: string) {
}

/**
 *
 * @param message the chunk to display in the thinking box.
 */
function displayThinking(message: string) {
}

/**
 * ends the line of thinking so new thinking calls appears on a separate line.
 */
function endLineOfThinking() {
}

