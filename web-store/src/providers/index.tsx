import { TanstackQueryProvider } from "./TanstackQuery";
import { GlobalRouterProvider } from "./TanstackRouter";

export function GlobalProviders() {
	return (
		<TanstackQueryProvider>
			<GlobalRouterProvider />
		</TanstackQueryProvider>
	);
}
