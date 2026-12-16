import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "./index.css";
import { GlobalProviders } from "./providers";

const rootElement = document.getElementById("root");

if (!rootElement) {
	throw new Error("Elemento com ID root não encontrado no DOM.");
}

createRoot(rootElement).render(
	<StrictMode>
		<GlobalProviders />
	</StrictMode>,
);
