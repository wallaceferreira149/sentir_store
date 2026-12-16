import { Link } from '@tanstack/react-router'
import { HeartHandshake, MessageCircle, Package, Ruler, Shirt, Sparkles, Truck } from 'lucide-react'
import { LeadForm } from './lead-form'

const passos = [
  {
    icone: MessageCircle,
    titulo: 'Receba o catálogo',
    texto: 'Enviamos os catálogos das fábricas pelo WhatsApp, com fotos, cores e tamanhos disponíveis.',
  },
  {
    icone: Sparkles,
    titulo: 'Escolha suas peças',
    texto: 'Você seleciona cor, tamanho e quantidade pelo link. O preço final já aparece com a nossa comissão.',
  },
  {
    icone: Truck,
    titulo: 'Confirme e receba',
    texto: 'Avisamos quando a peça chega, combinamos o pagamento e entregamos em Brasília por mototáxi ou retirada.',
  },
]

export function LandingPage() {
  return (
    <div className="min-h-screen bg-background">
      <header className="sticky top-0 z-10 border-b border-border bg-background/90 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-5xl items-center justify-between px-4">
          <a href="#inicio" className="flex items-center gap-2 font-semibold tracking-tight">
            <Shirt className="h-5 w-5 text-primary" />
            Renata Store
          </a>
          <nav className="flex items-center gap-4 text-sm">
            <a href="#como-funciona" className="hidden text-muted-foreground hover:text-foreground sm:inline">
              Como funciona
            </a>
            <a
              href="#contato"
              className="inline-flex h-9 items-center rounded-md bg-primary px-4 font-medium text-primary-foreground transition-colors hover:bg-primary/90"
            >
              Quero receber
            </a>
          </nav>
        </div>
      </header>

      <main id="inicio">
        <section className="mx-auto grid max-w-5xl gap-8 px-4 py-12 md:grid-cols-2 md:items-center md:py-20">
          <div className="space-y-5">
            <span className="inline-flex items-center gap-2 rounded-full bg-accent px-3 py-1 text-xs font-medium text-accent-foreground">
              <HeartHandshake className="h-3.5 w-3.5" />
              Atendimento local em Brasília
            </span>
            <h1 className="text-3xl font-semibold leading-tight tracking-tight sm:text-4xl md:text-5xl">
              Roupas de fábrica, escolhidas a dedo e com preço transparente.
            </h1>
            <p className="max-w-lg text-base text-muted-foreground sm:text-lg">
              A Renata Store seleciona peças direto das fábricas e organiza tudo para você: catálogo,
              escolha, confirmação e entrega. Sem planilha, sem surpresa no valor final.
            </p>
            <div className="flex flex-col gap-3 sm:flex-row">
              <a
                href="#contato"
                className="inline-flex h-11 items-center justify-center rounded-md bg-primary px-6 text-sm font-medium text-primary-foreground transition-colors hover:bg-primary/90"
              >
                Quero receber os catálogos
              </a>
              <a
                href="#como-funciona"
                className="inline-flex h-11 items-center justify-center rounded-md border border-input bg-card px-6 text-sm font-medium transition-colors hover:bg-muted"
              >
                Como funciona
              </a>
            </div>
            <p className="text-sm text-muted-foreground">
              Você só paga depois que a peça chega e o estoque é confirmado.
            </p>
          </div>

          <div className="relative overflow-hidden rounded-2xl border border-border bg-gradient-to-br from-accent/60 via-card to-secondary p-8">
            <div className="grid grid-cols-2 gap-4">
              {[
                { icone: Package, titulo: 'Peças sob demanda', texto: 'Sem estoque parado' },
                { icone: Ruler, titulo: 'Tamanho e cor', texto: 'Conferidos com você' },
                { icone: Truck, titulo: 'Entrega local', texto: 'Mototáxi ou retirada' },
                { icone: HeartHandshake, titulo: 'Atendimento direto', texto: 'Fale com a Renata' },
              ].map((item) => (
                <div key={item.titulo} className="rounded-xl border border-border bg-card/80 p-4">
                  <item.icone className="h-5 w-5 text-primary" />
                  <p className="mt-2 text-sm font-medium">{item.titulo}</p>
                  <p className="text-xs text-muted-foreground">{item.texto}</p>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section id="como-funciona" className="border-y border-border bg-card">
          <div className="mx-auto max-w-5xl px-4 py-12 md:py-16">
            <h2 className="text-2xl font-semibold tracking-tight">Como funciona</h2>
            <p className="mt-1 text-muted-foreground">Três passos simples, do catálogo à sua porta.</p>

            <ol className="mt-8 grid gap-4 md:grid-cols-3">
              {passos.map((passo, indice) => (
                <li key={passo.titulo} className="rounded-xl border border-border bg-background p-6">
                  <div className="flex items-center gap-3">
                    <span className="flex h-9 w-9 items-center justify-center rounded-full bg-primary/10 text-sm font-semibold text-primary">
                      {indice + 1}
                    </span>
                    <passo.icone className="h-5 w-5 text-primary" />
                  </div>
                  <h3 className="mt-4 font-semibold">{passo.titulo}</h3>
                  <p className="mt-1 text-sm text-muted-foreground">{passo.texto}</p>
                </li>
              ))}
            </ol>
          </div>
        </section>

        <section className="mx-auto max-w-5xl px-4 py-12 md:py-16">
          <div className="grid gap-8 md:grid-cols-2">
            <div className="space-y-4">
              <h2 className="text-2xl font-semibold tracking-tight">Tamanho e cor sem erro</h2>
              <p className="text-muted-foreground">
                Cada fábrica tem sua própria tabela de medidas. Antes de fechar o pedido, conferimos
                com você as medidas e a cor desejada.
              </p>
              <ul className="space-y-3 text-sm">
                <li className="flex gap-3">
                  <Ruler className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
                  <span>
                    <strong className="font-medium">Medidas:</strong> busto, cintura e quadril em
                    centímetros, sempre na descrição do catálogo.
                  </span>
                </li>
                <li className="flex gap-3">
                  <Sparkles className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
                  <span>
                    <strong className="font-medium">Cores:</strong> podem variar levemente entre lotes.
                    Se a diferença for grande, avisamos antes da confirmação.
                  </span>
                </li>
                <li className="flex gap-3">
                  <HeartHandshake className="mt-0.5 h-4 w-4 shrink-0 text-primary" />
                  <span>
                    <strong className="font-medium">Dúvida?</strong> Fale com a gente pelo WhatsApp antes
                    de escolher. É melhor confirmar do que trocar depois.
                  </span>
                </li>
              </ul>
            </div>

            <div className="rounded-xl border border-border bg-secondary/40 p-6">
              <h3 className="font-semibold">Compromissos da loja</h3>
              <ul className="mt-4 space-y-3 text-sm text-muted-foreground">
                <li>Preço final exibido antes da confirmação, com a comissão já incluída.</li>
                <li>Nenhuma cobrança antes da confirmação do estoque pela fábrica.</li>
                <li>Frete de entrega informado separadamente, antes do envio.</li>
                <li>Peça com defeito é substituída pela fábrica, sem custo para você.</li>
              </ul>
            </div>
          </div>
        </section>

        <section id="contato" className="border-t border-border bg-card">
          <div className="mx-auto grid max-w-5xl gap-8 px-4 py-12 md:grid-cols-2 md:py-16">
            <div className="space-y-3">
              <h2 className="text-2xl font-semibold tracking-tight">Quero receber os catálogos</h2>
              <p className="text-muted-foreground">
                Deixe seu nome e WhatsApp. Avisamos quando abrir um catálogo novo e explicamos como
                escolher as peças.
              </p>
              <p className="text-sm text-muted-foreground">
                Usamos seus dados apenas para contato e pedidos. Você pode pedir a exclusão quando
                quiser, conforme a Política de Privacidade.
              </p>
            </div>

            <div className="rounded-xl border border-border bg-background p-6">
              <LeadForm />
            </div>
          </div>
        </section>
      </main>

      <footer className="border-t border-border bg-background">
        <div className="mx-auto flex max-w-5xl flex-col gap-3 px-4 py-8 text-sm text-muted-foreground sm:flex-row sm:items-center sm:justify-between">
          <p>© {new Date().getFullYear()} Renata Store · Brasília, DF</p>
          <div className="flex flex-wrap items-center gap-4">
            <Link to="/privacidade" className="hover:text-foreground">
              Política de Privacidade
            </Link>
            <Link to="/login" className="hover:text-foreground">
              Acesso da loja
            </Link>
          </div>
        </div>
      </footer>
    </div>
  )
}
