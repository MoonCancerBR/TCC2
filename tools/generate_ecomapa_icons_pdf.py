from pathlib import Path
import re

from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Flowable, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "legenda_icones_ecomapa.pdf"

FONT_DIR = Path("C:/Windows/Fonts")
pdfmetrics.registerFont(TTFont("Arial", str(FONT_DIR / "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-Bold", str(FONT_DIR / "arialbd.ttf")))

INK = colors.HexColor("#111827")
MUTED = colors.HexColor("#4B5563")
ACCENT = colors.HexColor("#1F6B65")
LIGHT = colors.HexColor("#F3F7F6")
BORDER = colors.HexColor("#D7E1DF")

# Filled Material icon paths used by SupportNetworkIcon.imageVector() in the app.
ICON_PATHS = {
    "family": "M16,4 c0,-1.11 0.89,-2 2,-2 s2,0.89 2,2 s-0.89,2 -2,2 S16,5.11 16,4 Z M20,22 v-6 h2.5 C19.68,7.55 18.92,7 18.06,7 h-0.12 c-0.86,0 -1.63,0.55 -1.9,1.37 C16.26,11.55 17,12.68 17,14 v8 H20 Z M12.5,11.5 c0.83,0 1.5,-0.67 1.5,-1.5 s-0.67,-1.5 -1.5,-1.5 S11,9.17 11,10 S11.67,11.5 12.5,11.5 Z M5.5,6 c1.11,0 2,-0.89 2,-2 s-0.89,-2 -2,-2 s-2,0.89 -2,2 S4.39,6 5.5,6 Z M7.5,22 v-7 H9 V9 c0,-1.1 -0.9,-2 -2,-2 H4 C2.9,7 2,7.9 2,9 v6 h1.5 v7 H7.5 Z M14,22 v-4 h1 v-4 c0,-0.82 -0.68,-1.5 -1.5,-1.5 h-2 c-0.82,0 -1.5,0.68 -1.5,1.5 v4 h1 v4 H14 Z",
    "work": "M20,6 h-4 L16,4 c0,-1.11 -0.89,-2 -2,-2 h-4 c-1.11,0 -2,0.89 -2,2 v2 L4,6 c-1.11,0 -1.99,0.89 -1.99,2 L2,19 c0,1.11 0.89,2 2,2 h16 c1.11,0 2,-0.89 2,-2 L22,8 c0,-1.11 -0.89,-2 -2,-2 Z M14,6 h-4 L10,4 h4 v2 Z",
    "church": "M18,12.22 V9 V5 h2 V3 h-2 V1 h-2 v2 H9 v2 h2 v1.5 L6,9 v3.22 L2,14 v8 h8 v-3 c0,-1.1 0.9,-2 2,-2 s2,0.9 2,2 v3 h8 v-8 L18,12.22 Z M12,13.5 c-0.83,0 -1.5,-0.67 -1.5,-1.5 s0.67,-1.5 1.5,-1.5 s1.5,0.67 1.5,1.5 S12.83,13.5 12,13.5 Z",
    "groups": "M12,12.75 c1.63,0 3.07,0.39 4.24,0.9 c1.08,0.48 1.76,1.56 1.76,2.73 L18,18 H6 c0,-1.18 0.68,-2.26 1.76,-2.73 C8.93,13.14 10.37,12.75 12,12.75 Z M4,13 c1.1,0 2,-0.9 2,-2 c0,-1.1 -0.9,-2 -2,-2 s-2,0.9 -2,2 C2,12.1 2.9,13 4,13 Z M5.13,14.1 C4.76,14.04 4.39,14 4,14 c-0.99,0 -1.93,0.21 -2.78,0.58 C0.48,14.9 0,15.62 0,16.43 V18 v-1.61 C4.5,15.56 4.73,14.78 5.13,14.1 Z M20,13 c1.1,0 2,-0.9 2,-2 c0,-1.1 -0.9,-2 -2,-2 s-2,0.9 -2,2 C18,12.1 18.9,13 20,13 Z M24,16.43 c0,-0.81 -0.48,-1.53 -1.22,-1.85 C21.93,14.21 20.99,14 20,14 c-0.39,0 -0.76,0.04 -1.13,0.1 c0.4,0.68 0.63,1.46 0.63,2.29 V18 v-1.57 Z M12,6 c1.66,0 3,1.34 3,3 c0,1.66 -1.34,3 -3,3 s-3,-1.34 -3,-3 C9,7.34 10.34,6 12,6 Z",
    "health": "M19,3 L5,3 c-1.1,0 -1.99,0.9 -1.99,2 L3,19 c0,1.1 0.9,2 2,2 h14 c1.1,0 2,-0.9 2,-2 L21,5 c0,-1.1 -0.9,-2 -2,-2 Z M18,14 h-4 v4 h-4 v-4 L6,14 v-4 h4 L10,6 h4 v4 h4 v4 Z",
    "person": "M12,12 c2.21,0 4,-1.79 4,-4 s-1.79,-4 -4,-4 s-4,1.79 -4,4 s1.79,4 4,4 Z M12,14 c-2.67,0 -8,1.34 -8,4 v2 h16 v-2 c0,-2.66 -5.33,-4 -8,-4 Z",
}


class MaterialIcon(Flowable):
    TOKEN = re.compile(r"([MLCScszHhVvZz])|([-+]?(?:\d*\.\d+|\d+\.?\d*)(?:[eE][-+]?\d+)?)")
    ARG_COUNTS = {"M": 2, "L": 2, "C": 6, "S": 4, "H": 1, "V": 1}

    def __init__(self, path_data, size=17 * mm):
        super().__init__()
        self.path_data = path_data
        self.width = size
        self.height = size

    def draw(self):
        canvas = self.canv
        size = min(self.width, self.height)
        canvas.saveState()
        canvas.translate((self.width - size) / 2, (self.height - size) / 2 + size)
        canvas.scale(size / 24, -size / 24)
        canvas.setFillColor(colors.black)
        path = canvas.beginPath()
        tokens = [match.group(1) or float(match.group(2)) for match in self.TOKEN.finditer(self.path_data)]
        index = 0
        command = None
        x = y = start_x = start_y = control_x = control_y = 0.0
        previous = ""
        while index < len(tokens):
            if isinstance(tokens[index], str):
                command = tokens[index]
                index += 1
            if command in "Zz":
                path.close()
                x, y = start_x, start_y
                previous = command
                command = None
                continue

            count = self.ARG_COUNTS[command.upper()]
            args = tokens[index:index + count]
            index += count
            upper = command.upper()
            relative = command.islower()
            if upper == "M":
                x, y = (x + args[0], y + args[1]) if relative else (args[0], args[1])
                path.moveTo(x, y)
                start_x, start_y = x, y
                command = "l" if relative else "L"
            elif upper == "L":
                x, y = (x + args[0], y + args[1]) if relative else (args[0], args[1])
                path.lineTo(x, y)
            elif upper == "H":
                x = x + args[0] if relative else args[0]
                path.lineTo(x, y)
            elif upper == "V":
                y = y + args[0] if relative else args[0]
                path.lineTo(x, y)
            elif upper == "C":
                points = args if not relative else [x + args[0], y + args[1], x + args[2], y + args[3], x + args[4], y + args[5]]
                path.curveTo(*points)
                control_x, control_y = points[2], points[3]
                x, y = points[4], points[5]
            else:
                first_x, first_y = x, y
                if previous.upper() in {"C", "S"}:
                    first_x, first_y = 2 * x - control_x, 2 * y - control_y
                if relative:
                    second_x, second_y = x + args[0], y + args[1]
                    end_x, end_y = x + args[2], y + args[3]
                else:
                    second_x, second_y, end_x, end_y = args
                path.curveTo(first_x, first_y, second_x, second_y, end_x, end_y)
                control_x, control_y = second_x, second_y
                x, y = end_x, end_y
            previous = command
        canvas.drawPath(path, stroke=0, fill=1)
        canvas.restoreState()


def build_pdf():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        rightMargin=2 * cm,
        leftMargin=2 * cm,
        topMargin=1.7 * cm,
        bottomMargin=1.7 * cm,
        title="Ícones do Ecomapa",
        author="GenoMap",
    )
    base = getSampleStyleSheet()
    title_style = ParagraphStyle(
        "TitleEcomap", parent=base["Title"], fontName="Arial-Bold", fontSize=20,
        leading=25, textColor=INK, alignment=TA_LEFT, spaceAfter=5,
    )
    subtitle_style = ParagraphStyle(
        "SubtitleEcomap", parent=base["BodyText"], fontName="Arial", fontSize=10,
        leading=14, textColor=MUTED, spaceAfter=16,
    )
    header_style = ParagraphStyle(
        "HeaderEcomap", parent=base["BodyText"], fontName="Arial-Bold", fontSize=10,
        leading=13, textColor=colors.white,
    )
    body_style = ParagraphStyle(
        "BodyEcomap", parent=base["BodyText"], fontName="Arial", fontSize=10,
        leading=15, textColor=INK,
    )
    bold_style = ParagraphStyle(
        "BoldEcomap", parent=body_style, fontName="Arial-Bold",
    )
    descriptions = [
        ("family", "Família", "Familiares, cuidadores e vínculos domésticos."),
        ("work", "Trabalho", "Emprego, colegas, chefias e relações ocupacionais."),
        ("church", "Religioso", "Igrejas, grupos espirituais e práticas de fé."),
        ("groups", "Comunidade", "Vizinhança, grupos sociais, escola e atividades comunitárias."),
        ("health", "Saúde", "Serviços, profissionais e unidades de saúde."),
        ("person", "Outros", "Redes de apoio que não se encaixam nas categorias acima."),
    ]
    data = [[Paragraph("Imagem", header_style), Paragraph("Descrição", header_style)]]
    for icon, category, description in descriptions:
        data.append([MaterialIcon(ICON_PATHS[icon]), Paragraph(f"<b>{category}</b><br/>{description}", body_style)])

    table = Table(data, colWidths=[42 * mm, 130 * mm], rowHeights=[12 * mm] + [23 * mm] * len(descriptions))
    table.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), ACCENT),
        ("BACKGROUND", (0, 1), (-1, -1), colors.white),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT]),
        ("BOX", (0, 0), (-1, -1), 0.6, BORDER),
        ("INNERGRID", (0, 0), (-1, -1), 0.4, BORDER),
        ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("ALIGN", (0, 0), (0, -1), "CENTER"),
        ("LEFTPADDING", (0, 0), (-1, -1), 12),
        ("RIGHTPADDING", (0, 0), (-1, -1), 12),
        ("TOPPADDING", (0, 0), (-1, -1), 6),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
    ]))
    story = [
        Paragraph("Ícones do Ecomapa", title_style),
        Paragraph("Representações das categorias de redes de apoio usadas no aplicativo.", subtitle_style),
        table,
        Spacer(1, 10),
        Paragraph("Os ícones são os mesmos vetores Material usados nas bolhas e na lista de redes de apoio.", subtitle_style),
    ]
    doc.build(story)


if __name__ == "__main__":
    build_pdf()
    print(OUTPUT)
