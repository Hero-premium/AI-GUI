import {getElement} from "../../util/util.js";

export function getReturnButton() {
    return getElement("returnButton", HTMLButtonElement);
}

export function getSideBar() {
    return getElement("sideBar", HTMLDivElement)
}