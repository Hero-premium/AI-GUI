export function getElement<T extends HTMLElement>(id: string, type: new (...args: any[]) => T): T | null {
    const element = document.getElementById(id);
    if (!(element instanceof type)) {
        console.error(id + " not found or not a " + type);
        return null;
    }
    return element;
}