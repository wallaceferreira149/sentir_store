import { TanstackQueryProvider } from "./TanstackQuery";
import { GlobalRouterProvider } from "./TanstackRouter";
import { ThemeProvider } from "./ThemeProvider";

export function GlobalProviders() {
	return (
		<TanstackQueryProvider>
			<ThemeProvider defaultTheme="system" storageKey="sentir-store-theme">
				<GlobalRouterProvider />
			</ThemeProvider>
		</TanstackQueryProvider>
	);
}
