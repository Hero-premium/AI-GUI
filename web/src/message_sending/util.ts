import {getElement} from "../util/util.js";

/**
 * @return returns the button element "sendButton",
 * null if the button was not found or if isn't a {@link HTMLButtonElement}
 */
export function getButton(): HTMLButtonElement | null {
    return getElement("sendButton", HTMLButtonElement);
}

export function getInputBox() {
    return getElement("inputBox", HTMLTextAreaElement);
}

