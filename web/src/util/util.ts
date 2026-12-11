export function getElement<T extends HTMLElement>(id: string, type: new (...args: any[]) => T): T | null {
    const button = document.getElementById(id);
    if (!(button instanceof type)) {
        console.error(id + " not found or not a " + type);
        return null;
    }
    return button;
}