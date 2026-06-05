import { useEffect, useState } from "react";
import FileList from "./components/FileList";
import { getFiles,peerDownload } from "./services/api";
import FileUpload from "./components/FileUpload";

function App() {

    const [files, setFiles] = useState([]);
    const [flag,setFlag] = useState(0);

    useEffect(() => {

        async function loadFiles() {

            try {

                const data = await getFiles();

                setFiles(data);

            } catch (error) {

                console.error(error);
            }
        }

        loadFiles();

    }, [flag]);

    return (
        <div>
            <h1>PeerLink</h1>
            <FileUpload flag={flag} setFlag={setFlag}/>
            <FileList files={files} />
        </div>
    );
}

export default App;