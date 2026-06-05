import {
    getFiles,
    peerDownload
} from "../services/api";

function FileList({ files }) {

    const handlePeerDownload = async (filename) => {
            console.log("downloading"+filename)
            const result =
                    await peerDownload(
                            filename
                    );

            console.log(result);
        };

    return (
        <div>
            <h2>Uploaded Files</h2>

            <ul>
                {files.map((file) => (
                    <li key={file}>
                        <a href={`http://localhost:8081/download?file=${encodeURIComponent(file)}`}>{file}</a>
                        <button onClick={()=>handlePeerDownload(file)}>
                            Peer Download
                        </button>
                    </li>
                ))}
            </ul>
        </div>
    );
}

export default FileList;