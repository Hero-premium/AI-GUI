import {getReturnButton} from "./util.js";
import {getSideBar} from "../util.js";

export function attachMenuButtons() {
    attachReturnButtonListener()
}

function attachReturnButtonListener() {
    const returnButton = getReturnButton();
    if (returnButton == null) return;
    returnButton.addEventListener("click", event => onReturn(event));
}

function onReturn(event: Event | null) {
    if (event != null) event.preventDefault();
    const sideBar = getSideBar();
    if (sideBar == null) return;
    sideBar.classList.toggle("hidden");
}