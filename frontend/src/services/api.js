const BASE_URL = "http://localhost:8081";

export async function getFiles() {

    const response = await fetch(
        `${BASE_URL}/api/files`
    );

    return await response.json();
}

export async function peerDownload(filename){

    const response =
        await fetch(
            `${BASE_URL}/peer-download`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "text/plain"
                },
                body: filename
            }
        );

    return await response.json();
}

//export {getFiles};