import {sendMessage} from "../server_util/sockets/sender.js";
import {getButton, getInputBox} from "./util.js";
import {RequestType} from "../server_util/sockets/request_type.js";
import {displayUserMessage} from "../message_display/message_displayer.js";

export function attach() {
    onEnter()
    attachNotification()
}

function onEnter() {
    const input_box = getInputBox();
    if (input_box == null) return;
    input_box.addEventListener("keydown",
        async (e) => {
            if (e.shiftKey) return;
            if (e.key === "Enter") await onSubmit(e)
        })
}

async function onSubmit(event: Event) {
    event.preventDefault();
    const toSend = getInputs();
    if (toSend == null || toSend === "") return;
    displayUserMessage(toSend);
    await sendMessage({
        requestType: RequestType.CHAT,
        content: toSend,
    });
}

function getInputs(): string | null {
    const inputBox = getInputBox();
    if (inputBox == null) return null;
    const toSend = inputBox.value;
    inputBox.value = "";
    return toSend;
}

function attachNotification() {
    const button = getButton();
    if (button == null) return;
    button.addEventListener("click", onSubmit);
}