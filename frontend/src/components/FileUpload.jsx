import { useState } from "react";

function FileUpload({flag,setFlag}) {

    const [file, setFile] = useState(null);

    async function handleUpload() {

        if (!file) {
            return;
        }

        const formData = new FormData();

        formData.append(
            "file",
            file
        );

        console.log(file);

        const response =
            await fetch(
                "http://localhost:8081/upload",
                {
                    method: "POST",
                    body: formData
                }
            );

        setFlag((prev)=>prev+1);

        console.log(
            await response.text()
        );
    }

    return (
        <div>

            <h2>Upload File</h2>

            <input
                type="file"
                onChange={(e) =>
                    setFile(
                        e.target.files[0]
                    )
                }
            />

            <button onClick={handleUpload}>
                Upload
            </button>

        </div>
    );
}

export default FileUpload;