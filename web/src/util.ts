export function showServerDown(e: unknown) {
    if (e instanceof TypeError) alert("couldn't connect to the server, sure it's down?")
}