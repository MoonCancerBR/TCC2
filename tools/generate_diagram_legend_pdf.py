from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    Flowable,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "legenda_representacoes_genograma_ecomapa.pdf"

FONT_DIR = Path("C:/Windows/Fonts")
pdfmetrics.registerFont(TTFont("Arial", str(FONT_DIR / "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-Bold", str(FONT_DIR / "arialbd.ttf")))


PRIMARY = colors.HexColor("#2563EB")
INK = colors.HexColor("#111827")
MUTED = colors.HexColor("#4B5563")
LIGHT = colors.HexColor("#F8FAFC")
BORDER = colors.HexColor("#CBD5E1")
GREEN = colors.HexColor("#2E7D32")
RED = colors.HexColor("#CC0000")
BLUE = colors.HexColor("#1565C0")
ORANGE = colors.HexColor("#F59E0B")


class Sample(Flowable):
    def __init__(self, kind, width=34 * mm, height=16 * mm):
        super().__init__()
        self.kind = kind
        self.width = width
        self.height = height

    def draw(self):
        c = self.canv
        w, h = self.width, self.height
        c.setLineCap(1)
        c.setLineJoin(1)

        if self.kind == "male":
            c.setStrokeColor(INK)
            c.setLineWidth(1.8)
            c.rect(w / 2 - 12, h / 2 - 12, 24, 24)
        elif self.kind == "female":
            c.setStrokeColor(INK)
            c.setLineWidth(1.8)
            c.circle(w / 2, h / 2, 13)
        elif self.kind == "nonbinary":
            c.setStrokeColor(INK)
            c.setLineWidth(1.8)
            c.line(w / 2, h / 2 + 14, w / 2 + 14, h / 2)
            c.line(w / 2 + 14, h / 2, w / 2, h / 2 - 14)
            c.line(w / 2, h / 2 - 14, w / 2 - 14, h / 2)
            c.line(w / 2 - 14, h / 2, w / 2, h / 2 + 14)
        elif self.kind == "ego":
            c.setStrokeColor(INK)
            c.setLineWidth(2.2)
            c.circle(w / 2, h / 2, 14)
            c.setLineWidth(1.2)
            c.circle(w / 2, h / 2, 9)
        elif self.kind == "deceased":
            c.setStrokeColor(INK)
            c.setLineWidth(1.6)
            c.circle(w / 2, h / 2, 13)
            c.line(w / 2 - 10, h / 2 - 10, w / 2 + 10, h / 2 + 10)
            c.line(w / 2 + 10, h / 2 - 10, w / 2 - 10, h / 2 + 10)
        elif self.kind == "solid":
            self._line(INK, 3)
        elif self.kind == "thin":
            self._line(MUTED, 1.4)
        elif self.kind == "dashed-red":
            self._line(RED, 2.5, dash=[7, 5])
        elif self.kind == "dotted-orange":
            self._line(ORANGE, 2, dash=[2, 5])
        elif self.kind == "neutral":
            self._line(colors.HexColor("#999999"), 2)
        elif self.kind == "arrow-in":
            self._arrow(w - 5, h / 2, 5, h / 2, PRIMARY)
        elif self.kind == "arrow-out":
            self._arrow(5, h / 2, w - 5, h / 2, PRIMARY)
        elif self.kind == "arrow-both":
            self._arrow(5, h / 2, w - 5, h / 2, PRIMARY)
            self._arrow(w - 5, h / 2, 5, h / 2, PRIMARY)
        elif self.kind == "stress":
            self._line(RED, 2.5)
            c.setFillColor(RED)
            c.setStrokeColor(RED)
            x, y = w / 2, h / 2
            p = c.beginPath()
            p.moveTo(x, y + 12)
            p.lineTo(x - 7, y + 1)
            p.lineTo(x - 1, y + 1)
            p.lineTo(x - 4, y - 12)
            p.lineTo(x + 7, y + 2)
            p.lineTo(x + 1, y + 2)
            p.close()
            c.drawPath(p, fill=1, stroke=0)
        elif self.kind == "marriage":
            self._line(INK, 2)
        elif self.kind == "union":
            self._line(MUTED, 2, dash=[8, 5])
        elif self.kind == "separated":
            self._line(INK, 2)
            self._slash(RED, w / 2)
        elif self.kind == "divorced":
            self._line(INK, 2)
            self._slash(RED, w / 2 - 5)
            self._slash(RED, w / 2 + 5)
        elif self.kind == "bio":
            self._line(INK, 2)
        elif self.kind == "adoptive":
            self._line(BLUE, 2, dash=[6, 5])
        elif self.kind == "close":
            self._curve(GREEN, count=1)
        elif self.kind == "very-close":
            self._curve(GREEN, count=3)
        elif self.kind == "conflict":
            self._zigzag(RED)
        elif self.kind == "broken":
            self._curve(RED, count=1)
            self._slash(RED, w / 2 - 4)
            self._slash(RED, w / 2 + 4)
        elif self.kind == "distant":
            self._curve(colors.gray, count=1, dash=[5, 4])
        elif self.kind.startswith("icon-"):
            self._icon(self.kind.removeprefix("icon-"))

    def _line(self, color, width, dash=None):
        c = self.canv
        if dash:
            c.setDash(dash)
        c.setStrokeColor(color)
        c.setLineWidth(width)
        c.line(5, self.height / 2, self.width - 5, self.height / 2)
        c.setDash()

    def _arrow(self, x1, y1, x2, y2, color):
        c = self.canv
        c.setStrokeColor(color)
        c.setFillColor(color)
        c.setLineWidth(2)
        c.line(x1, y1, x2, y2)
        direction = 1 if x2 > x1 else -1
        p = c.beginPath()
        p.moveTo(x2, y2)
        p.lineTo(x2 - direction * 8, y2 + 5)
        p.lineTo(x2 - direction * 8, y2 - 5)
        p.close()
        c.drawPath(p, fill=1, stroke=0)

    def _slash(self, color, x):
        c = self.canv
        c.setStrokeColor(color)
        c.setLineWidth(2)
        c.line(x - 4, self.height / 2 - 10, x + 4, self.height / 2 + 10)

    def _curve(self, color, count=1, dash=None):
        c = self.canv
        c.setStrokeColor(color)
        c.setLineWidth(2)
        if dash:
            c.setDash(dash)
        offsets = [0] if count == 1 else [-5, 0, 5]
        for offset in offsets:
            p = c.beginPath()
            p.moveTo(5, self.height / 2 - 3 + offset)
            p.curveTo(self.width / 3, self.height + offset, self.width * 2 / 3, self.height + offset, self.width - 5, self.height / 2 - 3 + offset)
            c.drawPath(p, stroke=1, fill=0)
        c.setDash()

    def _zigzag(self, color):
        c = self.canv
        c.setStrokeColor(color)
        c.setLineWidth(2)
        x = 5
        y = self.height / 2
        step = 7
        p = c.beginPath()
        p.moveTo(x, y)
        up = True
        while x < self.width - 5:
            x += step
            p.lineTo(x, y + (5 if up else -5))
            up = not up
        c.drawPath(p, stroke=1, fill=0)

    def _icon(self, name):
        c = self.canv
        x, y = self.width / 2, self.height / 2
        c.setLineWidth(1.7)
        c.setStrokeColor(INK)
        c.setFillColor(colors.white)
        if name == "family":
            roof = c.beginPath()
            roof.moveTo(x - 13, y)
            roof.lineTo(x, y + 12)
            roof.lineTo(x + 13, y)
            c.drawPath(roof, stroke=1, fill=0)
            c.rect(x - 10, y - 12, 20, 12)
        elif name == "work":
            c.roundRect(x - 13, y - 8, 26, 17, 2, stroke=1, fill=0)
            c.line(x - 6, y + 9, x - 6, y + 13)
            c.line(x + 6, y + 9, x + 6, y + 13)
            c.line(x - 6, y + 13, x + 6, y + 13)
        elif name == "religion":
            c.line(x, y + 13, x, y - 13)
            c.line(x - 9, y + 5, x + 9, y + 5)
        elif name == "community":
            c.circle(x, y + 7, 5)
            c.circle(x - 11, y, 4)
            c.circle(x + 11, y, 4)
            c.arc(x - 8, y - 16, x + 8, y, 0, 180)
            c.arc(x - 18, y - 17, x - 4, y - 4, 0, 180)
            c.arc(x + 4, y - 17, x + 18, y - 4, 0, 180)
        elif name == "hand-heart":
            c.setStrokeColor(INK)
            c.line(x - 15, y - 5, x - 3, y - 5)
            c.line(x - 3, y - 5, x + 4, y - 1)
            c.line(x + 4, y - 1, x + 14, y - 5)
            c.setFillColor(RED)
            p = c.beginPath()
            p.moveTo(x, y + 1)
            p.curveTo(x - 8, y + 7, x - 4, y + 15, x, y + 9)
            p.curveTo(x + 4, y + 15, x + 8, y + 7, x, y + 1)
            c.drawPath(p, stroke=0, fill=1)
        elif name == "health":
            c.setFillColor(RED)
            c.rect(x - 3, y - 13, 6, 26, stroke=0, fill=1)
            c.rect(x - 13, y - 3, 26, 6, stroke=0, fill=1)
        elif name == "other":
            p = c.beginPath()
            p.moveTo(x, y + 13)
            p.lineTo(x + 13, y)
            p.lineTo(x, y - 13)
            p.lineTo(x - 13, y)
            p.close()
            c.drawPath(p, stroke=1, fill=0)
        elif name == "heart":
            c.setFillColor(RED)
            p = c.beginPath()
            p.moveTo(x, y - 9)
            p.curveTo(x - 18, y + 5, x - 10, y + 18, x, y + 8)
            p.curveTo(x + 10, y + 18, x + 18, y + 5, x, y - 9)
            c.drawPath(p, stroke=0, fill=1)
        elif name == "heart-outline":
            c.setStrokeColor(RED)
            c.setLineWidth(2)
            p = c.beginPath()
            p.moveTo(x, y - 9)
            p.curveTo(x - 18, y + 5, x - 10, y + 18, x, y + 8)
            p.curveTo(x + 10, y + 18, x + 18, y + 5, x, y - 9)
            c.drawPath(p, stroke=1, fill=0)
        elif name == "broken-heart":
            self._icon("heart")
            c.setStrokeColor(colors.white)
            c.setLineWidth(2)
            c.line(x, y + 8, x - 3, y + 1)
            c.line(x - 3, y + 1, x + 3, y - 4)
            c.line(x + 3, y - 4, x, y - 9)
        elif name == "sync-disabled":
            c.setStrokeColor(RED)
            c.setLineWidth(2)
            c.arc(x - 12, y - 10, x + 12, y + 14, 40, 170)
            c.arc(x - 12, y - 14, x + 12, y + 10, 220, 170)
            c.line(x - 12, y - 12, x + 12, y + 12)
        elif name == "social-distance":
            c.setStrokeColor(INK)
            c.circle(x - 12, y + 6, 4)
            c.circle(x + 12, y + 6, 4)
            c.arc(x - 20, y - 13, x - 4, y + 1, 0, 180)
            c.arc(x + 4, y - 13, x + 20, y + 1, 0, 180)
            c.setStrokeColor(BLUE)
            c.line(x - 4, y - 2, x + 4, y - 2)
            c.line(x - 4, y - 2, x - 1, y + 1)
            c.line(x - 4, y - 2, x - 1, y - 5)
            c.line(x + 4, y - 2, x + 1, y + 1)
            c.line(x + 4, y - 2, x + 1, y - 5)
        elif name == "warning":
            c.setStrokeColor(ORANGE)
            c.setFillColor(colors.HexColor("#FEF3C7"))
            p = c.beginPath()
            p.moveTo(x, y + 14)
            p.lineTo(x + 15, y - 12)
            p.lineTo(x - 15, y - 12)
            p.close()
            c.drawPath(p, stroke=1, fill=1)
            c.setFillColor(INK)
            c.setFont("Arial-Bold", 12)
            c.drawCentredString(x, y - 7, "!")
        elif name == "person":
            c.circle(x, y + 7, 5)
            c.arc(x - 11, y - 14, x + 11, y + 5, 0, 180)


def make_paragraph(text, style):
    return Paragraph(text, style)


def section(title, styles):
    return [
        Spacer(1, 8),
        Paragraph(title, styles["Section"]),
        Spacer(1, 5),
    ]


def legend_table(rows, styles):
    data = [[Sample(kind), Paragraph(label, styles["CellBold"]), Paragraph(desc, styles["Cell"])] for kind, label, desc in rows]
    table = Table(data, colWidths=[38 * mm, 40 * mm, 94 * mm], hAlign="LEFT")
    table.setStyle(
        TableStyle(
            [
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("BACKGROUND", (0, 0), (-1, -1), colors.white),
                ("BOX", (0, 0), (-1, -1), 0.4, BORDER),
                ("INNERGRID", (0, 0), (-1, -1), 0.25, BORDER),
                ("LEFTPADDING", (0, 0), (-1, -1), 7),
                ("RIGHTPADDING", (0, 0), (-1, -1), 7),
                ("TOPPADDING", (0, 0), (-1, -1), 6),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
            ]
        )
    )
    return table


def build_pdf():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        rightMargin=1.55 * cm,
        leftMargin=1.55 * cm,
        topMargin=1.4 * cm,
        bottomMargin=1.35 * cm,
            title="Legenda de Representações - Genograma e Ecomapa",
        author="GenoMap",
    )

    base = getSampleStyleSheet()
    styles = {
        "Title": ParagraphStyle(
            "Title",
            parent=base["Title"],
            fontName="Arial-Bold",
            fontSize=20,
            leading=24,
            textColor=INK,
            alignment=TA_CENTER,
            spaceAfter=6,
        ),
        "Subtitle": ParagraphStyle(
            "Subtitle",
            parent=base["BodyText"],
            fontName="Arial",
            fontSize=10.5,
            leading=15,
            textColor=MUTED,
            alignment=TA_CENTER,
            spaceAfter=12,
        ),
        "Section": ParagraphStyle(
            "Section",
            parent=base["Heading2"],
            fontName="Arial-Bold",
            fontSize=13,
            leading=16,
            textColor=PRIMARY,
            spaceBefore=6,
            spaceAfter=4,
        ),
        "Cell": ParagraphStyle(
            "Cell",
            parent=base["BodyText"],
            fontName="Arial",
            fontSize=8.5,
            leading=11,
            textColor=MUTED,
        ),
        "CellBold": ParagraphStyle(
            "CellBold",
            parent=base["BodyText"],
            fontName="Arial-Bold",
            fontSize=8.5,
            leading=11,
            textColor=INK,
        ),
        "Note": ParagraphStyle(
            "Note",
            parent=base["BodyText"],
            fontName="Arial",
            fontSize=8.8,
            leading=12,
            textColor=MUTED,
            backColor=LIGHT,
            borderColor=BORDER,
            borderWidth=0.4,
            borderPadding=6,
            spaceAfter=8,
        ),
    }

    story = [
        Paragraph("Legenda das representações", styles["Title"]),
        Paragraph("Genograma e ecomapa - simbologia, ícones e tipos de relação usados no aplicativo.", styles["Subtitle"]),
        Paragraph(
            "Este material organiza as representações por categoria para consulta durante leitura clínica, apresentação ou anexação ao trabalho.",
            styles["Note"],
        ),
    ]

    story += section("Ecomapa - ícones das redes de apoio", styles)
    story.append(
        legend_table(
            [
                ("icon-family", "Família", "Familiares, cuidadores próximos e vínculos domésticos."),
                ("icon-work", "Trabalho", "Emprego, colegas, chefias e relações ocupacionais."),
                ("icon-religion", "Religioso", "Igreja, grupos espirituais, lideranças e práticas de fé."),
                ("icon-community", "Comunidade", "Vizinhança, grupos sociais, escola, lazer e território."),
                ("icon-health", "Saúde", "Serviços, profissionais, unidades de saúde e rede terapêutica."),
                ("icon-other", "Outros", "Apoios que não se encaixam nas categorias anteriores."),
            ],
            styles,
        )
    )

    story += section("Ecomapa - qualidade, direção e alertas da relação", styles)
    story.append(
        legend_table(
            [
                ("solid", "Linha grossa", "Relação forte, frequente ou muito significativa para o cuidado."),
                ("thin", "Linha fina", "Relação fraca, pouco frequente ou com baixa disponibilidade."),
                ("dashed-red", "Linha tracejada vermelha", "Relação conflituosa, marcada por tensão ou desgaste."),
                ("dotted-orange", "Linha pontilhada laranja", "Relação compensatória, acionada em momentos específicos."),
                ("neutral", "Linha cinza", "Relação neutra ou ainda sem qualificação clínica definida."),
                ("arrow-in", "Seta para o paciente", "A rede oferece ou entrega apoio ao paciente."),
                ("arrow-out", "Seta para a rede", "O paciente oferece apoio, cuidado ou recursos para aquela rede."),
                ("arrow-both", "Setas nos dois sentidos", "Há troca mútua de apoio entre paciente e rede."),
                ("stress", "Marcador ou borda vermelha", "Indica que o vínculo pode gerar estresse ao paciente."),
            ],
            styles,
        )
    )

    story += section("Genograma - representação das pessoas", styles)
    story.append(
        legend_table(
            [
                ("male", "Quadrado", "Pessoa identificada como masculina."),
                ("female", "Círculo", "Pessoa identificada como feminina."),
                ("nonbinary", "Losango", "Pessoa não-binária, outro gênero ou gênero não informado."),
                ("ego", "Símbolo duplo", "Paciente central do genograma, também chamado de ego."),
                ("deceased", "X sobre o simbolo", "Pessoa falecida."),
            ],
            styles,
        )
    )

    story += section("Genograma - vínculos conjugais e filiação", styles)
    story.append(
        legend_table(
            [
                ("marriage", "Linha contínua preta", "Casamento formal entre dois membros."),
                ("union", "Linha tracejada", "União estável, namoro ou vínculo conjugal menos formalizado."),
                ("separated", "Um traço vermelho", "Separação do casal."),
                ("divorced", "Dois traços vermelhos", "Divórcio."),
                ("bio", "Filiação biológica", "Linha contínua preta ligando pais ou responsáveis ao filho."),
                ("adoptive", "Filiação adotiva", "Linha tracejada azul para vínculo adotivo."),
            ],
            styles,
        )
    )

    story += section("Genograma - laços emocionais", styles)
    story.append(
        legend_table(
            [
                ("close", "Linha verde curva", "Proximidade emocional."),
                ("very-close", "Duas ou três curvas verdes", "Vínculo muito próximo, intenso ou fundido."),
                ("conflict", "Ziguezague vermelho", "Relação conflituosa."),
                ("broken", "Linha cortada", "Vínculo rompido."),
                ("distant", "Linha cinza tracejada", "Relação distante."),
            ],
            styles,
        )
    )

    story += section("Genograma - ícones usados nas listas de relações", styles)
    story.append(
        legend_table(
            [
                ("icon-heart", "Ativo", "Relação conjugal ativa ou laço emocional muito próximo."),
                ("icon-heart-outline", "Próximo", "Vínculo emocional positivo ou de proximidade."),
                ("icon-social-distance", "Distante", "Relação com pouco contato ou baixa proximidade."),
                ("icon-sync-disabled", "Separado", "Relação conjugal encerrada por separação."),
                ("icon-broken-heart", "Divorciado ou rompido", "Relação conjugal encerrada por divórcio ou laço emocional interrompido."),
                ("icon-warning", "Conflituoso", "Relação marcada por conflito."),
                ("icon-community", "Biológico", "Vínculo de filiação biológica."),
                ("icon-hand-heart", "Adotivo", "Vínculo de adoção."),
                ("icon-family", "Criação", "Vínculo de cuidado ou criação sem filiação biológica."),
                ("icon-person", "Não especificado", "Usado quando o tipo informado não corresponde a uma categoria prevista."),
            ],
            styles,
        )
    )

    def footer(canvas, doc_obj):
        canvas.saveState()
        canvas.setFont("Arial", 8)
        canvas.setFillColor(colors.HexColor("#64748B"))
        canvas.drawString(doc_obj.leftMargin, 10 * mm, "GenoMap - legenda de representações")
        canvas.drawRightString(A4[0] - doc_obj.rightMargin, 10 * mm, f"Pagina {doc_obj.page}")
        canvas.restoreState()

    doc.build(story, onFirstPage=footer, onLaterPages=footer)


if __name__ == "__main__":
    build_pdf()
    print(OUTPUT)
