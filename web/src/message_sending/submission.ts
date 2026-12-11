import {sendMessage} from "../main.js";
import {getButton, getInputBox} from "./util.js";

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
    await sendMessage(toSend);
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