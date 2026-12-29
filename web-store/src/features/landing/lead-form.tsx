import { zodResolver } from "@hookform/resolvers/zod";
import { useMutation } from "@tanstack/react-query";
import { CheckCircle2, Send } from "lucide-react";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { ApiError } from "@/api/apiError";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { mascararTelefone } from "@/lib/format";

const leadSchema = z.object({
	name: z.string().trim().min(3, "Informe seu nome completo"),
	phone: z
		.string()
		.refine(
			(value) => value.replace(/\D/g, "").length === 11,
			"Informe DDD + 9 dígitos",
		),
	city: z.string().trim().max(80, "Cidade muito longa").optional(),
	isConsent: z
		.boolean()
		.refine(
			(value) => value === true,
			"É necessário aceitar a Política de Privacidade",
		),
	website: z.string().optional(),
});

type LeadForm = z.infer<typeof leadSchema>;

export function LeadForm() {
	const [sent, setSent] = useState(false);
	const [error, setError] = useState<string | null>(null);

	const {
		register,
		control,
		handleSubmit,
		reset,
		formState: { errors },
	} = useForm<LeadForm>({
		resolver: zodResolver(leadSchema),
		defaultValues: {
			name: "",
			phone: "",
			city: "",
			isConsent: false,
			website: "",
		},
	});

	async function createLead(): Promise<any> {
		await console.log("lead criado");
	}

	const _pushForm = useMutation({
		mutationFn: createLead,
		onSuccess: () => {
			setSent(true);
			setError(null);
			reset();
		},
		onError: (err) => {
			if (err instanceof ApiError) {
				setError(err.message);
			} else {
				setError(
					"Não foi possível enviar agora. Tente novamente em instantes.",
				);
			}
		},
	});

	if (sent) {
		return (
			<div
				className="flex flex-col items-center gap-3 rounded-xl border border-primary/30 bg-accent/40 p-8 text-center"
				role="status"
				aria-live="polite"
			>
				<CheckCircle2 className="h-10 w-10 text-primary" />
				<p className="text-lg font-semibold">Recebemos seu contato!</p>
				<p className="max-w-sm text-sm text-muted-foreground">
					Em breve enviaremos os próximos catálogos pelo WhatsApp. Obrigada pelo
					interesse.
				</p>
				<Button variant="ghost" onClick={() => setSent(false)}>
					Enviar outro contato
				</Button>
			</div>
		);
	}

	return (
		<form
			className="space-y-4"
			noValidate
			// onSubmit={handleSubmit((data) => envio.mutate(data))}
		>
			<div className="space-y-2">
				<Label htmlFor="lead-nome">Nome completo</Label>
				<Input
					id="lead-nome"
					autoComplete="name"
					placeholder="Maria Silva"
					{...register("name")}
				/>
				{errors.name && (
					<p className="text-sm text-destructive">{errors.name.message}</p>
				)}
			</div>

			<div className="grid gap-4 sm:grid-cols-2">
				<div className="space-y-2">
					<Label htmlFor="lead-phone">WhatsApp</Label>
					<Controller
						control={control}
						name="phone"
						render={({ field }) => (
							<Input
								id="lead-phone"
								inputMode="tel"
								autoComplete="tel"
								placeholder="(61) 99999-0000"
								value={field.value}
								onBlur={field.onBlur}
								onChange={(evento) =>
									field.onChange(mascararTelefone(evento.target.value))
								}
							/>
						)}
					/>
					{errors.phone && (
						<p className="text-sm text-destructive">{errors.phone.message}</p>
					)}
				</div>

				<div className="space-y-2">
					<Label htmlFor="lead-cidade">Cidade (opcional)</Label>
					<Input
						id="lead-city"
						autoComplete="address-level2"
						placeholder="Brasília"
						{...register("city")}
					/>
					{errors.city && (
						<p className="text-sm text-destructive">{errors.city.message}</p>
					)}
				</div>
			</div>

			{/* Honeypot antispam: invisível para pessoas, atrativo para robôs. */}
			<div
				className="absolute -left-[9999px] h-0 w-0 overflow-hidden"
				aria-hidden="true"
			>
				<label htmlFor="lead-website">Não preencha este campo</label>
				<input
					id="lead-website"
					tabIndex={-1}
					autoComplete="off"
					{...register("website")}
				/>
			</div>

			<label className="flex items-start gap-3 rounded-md border border-border p-3 text-sm">
				<input
					type="checkbox"
					className="mt-0.5 h-4 w-4 accent-[var(--primary)]"
					{...register("isConsent")}
				/>
				<span className="text-muted-foreground">
					Quero receber catálogos e contato da loja pelo WhatsApp, conforme a{" "}
					<a
						href="/privacidade"
						className="font-medium text-primary underline-offset-4 hover:underline"
					>
						Política de Privacidade
					</a>
					.
				</span>
			</label>
			{errors.isConsent && (
				<p className="text-sm text-destructive">{errors.isConsent.message}</p>
			)}

			{error && (
				<p
					className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive"
					role="alert"
				>
					{error}
				</p>
			)}

			<Button
				type="submit"
				size="lg"
				className="w-full"
				// disabled={envio.isPending}
			>
				<Send className="h-4 w-4" />
				{/* {envio.isPending ? "Enviando…" : "Quero receber os catálogos"} */}
			</Button>
		</form>
	);
}
