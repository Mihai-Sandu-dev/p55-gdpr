#!/usr/bin/env python3
"""Build the GDPoRtal logo SVGs (D-013): the shield from the source SVG, and the text
drawn as shapes from Montserrat, so no font is loaded at runtime.

Standard library only. The fonts are inputs, not committed: Montserrat-Bold.ttf and
Montserrat-Medium.ttf from https://github.com/JulietaUla/Montserrat (fonts/ttf/,
SIL Open Font License 1.1, see OFL-Montserrat.txt).

    python3 docs/design/logo/build_logo.py \\
        --bold Montserrat-Bold.ttf --medium Montserrat-Medium.ttf \\
        --source imageFiles/gdportal365-logo.svg --out docs/design/logo

Writes gdportal-logo.svg (shield, name, slogan on one line), gdportal-logo-stacked.svg
(slogan on two lines, for narrow screens), gdportal-header.svg (shield and name) and
gdportal-mark.svg (shield only: favicon). Text is filled with currentColor, so the page
sets its color (color-text on a page, color-on-brand on the header).

The mocks' logo (D-016) is "GDPoRtal 365", written next to the app's files and used
only in docs/design/mocks/:

    python3 docs/design/logo/build_logo.py ... --name "GDPoRtal 365" --file-prefix gdportal365

(no mark: the shield is the same).
"""
import argparse
import re
import struct
from pathlib import Path

NAME = "GDPoRtal"
SLOGAN = "CONFORMITATE. SIGURANȚĂ. ÎN FIECARE ZI."
SLOGAN_LINES = ("CONFORMITATE. SIGURANȚĂ.", "ÎN FIECARE ZI.")

# Layout in the source SVG's coordinates (viewBox 0 0 1600 460): the shield spans
# x 5..400, y 32..430; the text starts where the source's text did.
NAME_X, NAME_BASELINE, NAME_SIZE, NAME_TRACKING = 430, 258, 132, -3
SLOGAN_X, SLOGAN_BASELINE, SLOGAN_SIZE, SLOGAN_TRACKING = 436, 326, 31, 7
SLOGAN_LINE_GAP = 44
# Stacked (narrow screens): the shield is small, as in the header, and the slogan
# slogan is a bit larger with tighter tracking, so at 328 px wide (a 360 px phone) it is
# still >= 12 px and no line is wider than the name.
STACKED_SLOGAN_SIZE, STACKED_SLOGAN_TRACKING, STACKED_LINE_GAP = 33, 6, 46
SHIELD_BOX = (0, 20, 410, 420)  # x, y, width, height that holds the shield and its orbit
SHIELD_CENTER_Y = 231
# Header: the shield shrinks to about twice the height of the capitals, so the name
# stays readable in a 56 px bar; it is centred on the capitals.
HEADER_SHIELD_SCALE = 0.5
HEADER_NAME_X = 228


class Font:
    """The parts of a TrueType font needed to draw text: cmap, hmtx, glyf, GPOS kerning."""

    def __init__(self, path):
        self.data = Path(path).read_bytes()
        num_tables = struct.unpack(">H", self.data[4:6])[0]
        self.tables = {}
        for i in range(num_tables):
            tag, _, offset, length = struct.unpack(">4sIII", self.data[12 + 16 * i:28 + 16 * i])
            self.tables[tag.decode()] = (offset, length)
        self.units_per_em = self.u16(self.table("head") + 18)
        self.long_loca = self.i16(self.table("head") + 50) == 1
        self.num_glyphs = self.u16(self.table("maxp") + 4)
        self.num_hmetrics = self.u16(self.table("hhea") + 34)
        self.cmap = self.read_cmap()
        self.kerning = self.read_kerning()

    def table(self, tag):
        return self.tables[tag][0]

    def u16(self, o):
        return struct.unpack(">H", self.data[o:o + 2])[0]

    def i16(self, o):
        return struct.unpack(">h", self.data[o:o + 2])[0]

    def u32(self, o):
        return struct.unpack(">I", self.data[o:o + 4])[0]

    def read_cmap(self):
        base = self.table("cmap")
        for i in range(self.u16(base + 2)):
            platform, encoding, offset = struct.unpack(">HHI", self.data[base + 4 + 8 * i:base + 12 + 8 * i])
            sub = base + offset
            if platform == 3 and encoding in (1, 10) and self.u16(sub) == 4:
                return self.read_cmap4(sub)
        raise ValueError("no Unicode BMP cmap (format 4)")

    def read_cmap4(self, sub):
        segs = self.u16(sub + 6) // 2
        ends, starts = sub + 14, sub + 16 + 2 * segs
        deltas, ranges = starts + 2 * segs, starts + 4 * segs
        mapping = {}
        for s in range(segs):
            start, end = self.u16(starts + 2 * s), self.u16(ends + 2 * s)
            delta, range_offset = self.i16(deltas + 2 * s), self.u16(ranges + 2 * s)
            for code in range(start, end + 1):
                if code == 0xFFFF:
                    continue
                if range_offset == 0:
                    glyph = (code + delta) & 0xFFFF
                else:
                    at = ranges + 2 * s + range_offset + 2 * (code - start)
                    glyph = self.u16(at)
                    glyph = (glyph + delta) & 0xFFFF if glyph else 0
                mapping[code] = glyph
        return mapping

    def cap_height(self):
        """Capital height from OS/2 (version 2+), else the height of "H"."""
        os2 = self.table("OS/2")
        if self.u16(os2) >= 2:
            return self.i16(os2 + 88)
        return max(y for c in self.contours(self.glyph("H")) for _, y, _ in c)

    def glyph(self, char):
        g = self.cmap.get(ord(char), 0)
        if g == 0:
            raise ValueError(f"the font has no glyph for {char!r}")
        return g

    def advance(self, g):
        hmtx = self.table("hmtx")
        return self.u16(hmtx + 4 * min(g, self.num_hmetrics - 1))

    def glyph_range(self, g):
        loca = self.table("loca")
        if self.long_loca:
            return self.u32(loca + 4 * g), self.u32(loca + 4 * g + 4)
        return 2 * self.u16(loca + 2 * g), 2 * self.u16(loca + 2 * g + 2)

    def contours(self, g, transform=(1, 0, 0, 1, 0, 0)):
        """The glyph's contours as lists of (x, y, on_curve), in font units."""
        start, end = self.glyph_range(g)
        if start == end:
            return []
        o = self.table("glyf") + start
        n = self.i16(o)
        if n >= 0:
            pts = self.simple_glyph(o, n)
        else:
            return self.composite_glyph(o, transform)
        a, b, c, d, e, f = transform
        return [[(a * x + c * y + e, b * x + d * y + f, on) for x, y, on in contour] for contour in pts]

    def simple_glyph(self, o, n):
        end_pts = [self.u16(o + 10 + 2 * i) for i in range(n)]
        count = end_pts[-1] + 1 if end_pts else 0
        p = o + 10 + 2 * n
        p += 2 + self.u16(p)
        flags = []
        while len(flags) < count:
            flag = self.data[p]
            p += 1
            flags.append(flag)
            if flag & 8:
                flags.extend([flag] * self.data[p])
                p += 1
        coords = []
        for short, same in ((2, 16), (4, 32)):
            value, values = 0, []
            for flag in flags:
                if flag & short:
                    delta = self.data[p]
                    p += 1
                    value += delta if flag & same else -delta
                elif not flag & same:
                    value += self.i16(p)
                    p += 2
                values.append(value)
            coords.append(values)
        points = [(x, y, bool(fl & 1)) for x, y, fl in zip(coords[0], coords[1], flags)]
        contours, first = [], 0
        for last in end_pts:
            contours.append(points[first:last + 1])
            first = last + 1
        return contours

    def composite_glyph(self, o, transform):
        p, result = o + 10, []
        while True:
            flags, component = self.u16(p), self.u16(p + 2)
            p += 4
            if flags & 1:
                dx, dy = self.i16(p), self.i16(p + 2)
                p += 4
            else:
                dx, dy = struct.unpack(">bb", self.data[p:p + 2])
                p += 2
            if not flags & 2:
                raise ValueError("composite glyphs aligned by point numbers are not supported")
            a, b, c, d = 1.0, 0.0, 0.0, 1.0
            if flags & 8:
                a = d = self.i16(p) / 16384
                p += 2
            elif flags & 0x40:
                a, d = self.i16(p) / 16384, self.i16(p + 2) / 16384
                p += 4
            elif flags & 0x80:
                a, b, c, d = (self.i16(p + 2 * i) / 16384 for i in range(4))
                p += 8
            ta, tb, tc, td, te, tf = transform
            combined = (ta * a + tc * b, tb * a + td * b, ta * c + tc * d, tb * c + td * d,
                        ta * dx + tc * dy + te, tb * dx + td * dy + tf)
            result.extend(self.contours(component, combined))
            if not flags & 0x20:
                return result

    # --- GPOS pair kerning (lookup type 2, or type 9 wrapping type 2) ---

    def read_kerning(self):
        if "GPOS" not in self.tables:
            return []
        gpos = self.table("GPOS")
        features, lookups = gpos + self.u16(gpos + 6), gpos + self.u16(gpos + 8)
        kern_lookups = set()
        for i in range(self.u16(features)):
            tag = self.data[features + 2 + 6 * i:features + 6 + 6 * i]
            if tag == b"kern":
                feature = features + self.u16(features + 6 + 6 * i)
                kern_lookups.update(self.u16(feature + 4 + 2 * j) for j in range(self.u16(feature + 2)))
        subtables = []
        for index in sorted(kern_lookups):
            lookup = lookups + self.u16(lookups + 2 + 2 * index)
            kind, count = self.u16(lookup), self.u16(lookup + 4)
            group = []
            for j in range(count):
                sub = lookup + self.u16(lookup + 6 + 2 * j)
                sub_kind = kind
                if kind == 9:
                    sub_kind, sub = self.u16(sub + 2), sub + self.u32(sub + 4)
                if sub_kind == 2:
                    group.append(sub)
            subtables.append(group)
        return subtables

    def coverage(self, o, g):
        if self.u16(o) == 1:
            for i in range(self.u16(o + 2)):
                if self.u16(o + 4 + 2 * i) == g:
                    return i
            return None
        for i in range(self.u16(o + 2)):
            start, end, index = struct.unpack(">HHH", self.data[o + 4 + 6 * i:o + 10 + 6 * i])
            if start <= g <= end:
                return index + g - start
        return None

    def glyph_class(self, o, g):
        if self.u16(o) == 1:
            start, count = self.u16(o + 2), self.u16(o + 4)
            return self.u16(o + 6 + 2 * (g - start)) if start <= g < start + count else 0
        for i in range(self.u16(o + 2)):
            start, end, cls = struct.unpack(">HHH", self.data[o + 4 + 6 * i:o + 10 + 6 * i])
            if start <= g <= end:
                return cls
        return 0

    @staticmethod
    def value_size(fmt):
        return 2 * bin(fmt).count("1")

    def x_advance(self, o, fmt):
        if not fmt & 4:
            return 0
        skip = 2 * bin(fmt & 3).count("1")
        return self.i16(o + skip)

    def kern(self, left, right):
        total = 0
        for group in self.kerning:
            for sub in group:
                index = self.coverage(sub + self.u16(sub + 2), left)
                if index is None:
                    continue
                vf1, vf2 = self.u16(sub + 4), self.u16(sub + 6)
                record = 2 + self.value_size(vf1) + self.value_size(vf2)
                if self.u16(sub) == 1:
                    pair_set = sub + self.u16(sub + 10 + 2 * index)
                    found = None
                    for k in range(self.u16(pair_set)):
                        r = pair_set + 2 + record * k
                        if self.u16(r) == right:
                            found = self.x_advance(r + 2, vf1)
                            break
                    if found is None:
                        continue
                    total += found
                else:
                    c1 = self.glyph_class(sub + self.u16(sub + 8), left)
                    c2 = self.glyph_class(sub + self.u16(sub + 10), right)
                    c2_count = self.u16(sub + 14)
                    size = self.value_size(vf1) + self.value_size(vf2)
                    r = sub + 16 + (c1 * c2_count + c2) * size
                    total += self.x_advance(r, vf1)
                break
        return total


def contour_path(contour, x0, baseline, scale):
    """One TrueType contour (quadratic) as SVG path commands, y flipped."""
    def pt(p):
        return f"{x0 + p[0] * scale:.1f} {baseline - p[1] * scale:.1f}"

    n = len(contour)
    start = next((i for i, p in enumerate(contour) if p[2]), None)
    if start is None:  # all off-curve: start at the midpoint of the first two
        a, b = contour[0], contour[1]
        contour = [((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, True)] + contour[1:] + [contour[0]]
        start, n = 0, len(contour)
    points = contour[start:] + contour[:start]
    out = [f"M{pt(points[0])}"]
    i = 1
    while i <= n:
        p = points[i % n]
        if p[2]:
            out.append(f"L{pt(p)}")
            i += 1
            continue
        nxt = points[(i + 1) % n]
        if nxt[2]:
            out.append(f"Q{pt(p)} {pt(nxt)}")
            i += 2
        else:
            mid = ((p[0] + nxt[0]) / 2, (p[1] + nxt[1]) / 2, True)
            out.append(f"Q{pt(p)} {pt(mid)}")
            i += 1
    out.append("Z")
    return "".join(out)


def text_path(font, text, x, baseline, size, tracking):
    """The text as one SVG path, with kerning and tracking; returns (d, end_x)."""
    scale = size / font.units_per_em
    parts, pen, previous = [], x, None
    for char in text:
        g = font.glyph(char)
        if previous is not None:
            pen += font.kern(previous, g) * scale + tracking
        parts.extend(contour_path(c, pen, baseline, scale) for c in font.contours(g))
        pen += font.advance(g) * scale
        previous = g
    return "".join(parts), pen


def shield(source, prefix):
    """The source SVG's defs and drawing without its <text>, with ids prefixed so two
    logos inlined in one page do not share gradient ids."""
    svg = Path(source).read_text(encoding="utf-8")
    defs = re.search(r"<defs>.*?</defs>", svg, re.S).group(0)
    body = svg[svg.index("</defs>") + len("</defs>"):]
    body = re.sub(r"<text\b.*?</text>", "", body, flags=re.S)
    body = re.sub(r"<!--.*?-->", "", body, flags=re.S)
    body = body.replace("</svg>", "")
    for old in re.findall(r'id="([^"]+)"', defs):
        defs = defs.replace(f'id="{old}"', f'id="{prefix}-{old}"')
        body = body.replace(f"url(#{old})", f"url(#{prefix}-{old})")
    if "<script" in body or "href" in body or "<script" in defs:
        raise ValueError("the source SVG contains a script or a link")
    lines = [line.strip() for line in (defs + body).splitlines() if line.strip()]
    return "\n  ".join(lines)


def svg(view_box, content, name=NAME):
    x, y, w, h = view_box
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{x:.0f} {y:.0f} {w:.0f} {h:.0f}" '
            f'width="{w:.0f}" height="{h:.0f}" role="img" aria-label="{name}">\n'
            f"  <title>{name}</title>\n  {content}\n</svg>\n")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--bold", required=True, help="Montserrat-Bold.ttf (the name)")
    parser.add_argument("--medium", required=True, help="Montserrat-Medium.ttf (the slogan)")
    parser.add_argument("--source", required=True, help="the source SVG with the shield")
    parser.add_argument("--out", required=True, help="output directory")
    parser.add_argument("--name", default=NAME, help=f"the name drawn in the logo (default {NAME!r})")
    parser.add_argument("--file-prefix", default="gdportal", help="output file prefix (default gdportal)")
    args = parser.parse_args()
    if any(c in args.name for c in "<>&\""):
        raise ValueError("the name may not contain < > & or a double quote")
    bold, medium, out = Font(args.bold), Font(args.medium), Path(args.out)

    name_d, name_end = text_path(bold, args.name, NAME_X, NAME_BASELINE, NAME_SIZE, NAME_TRACKING)
    slogan_d, slogan_end = text_path(medium, SLOGAN, SLOGAN_X, SLOGAN_BASELINE, SLOGAN_SIZE, SLOGAN_TRACKING)
    stacked_slogan_x = HEADER_NAME_X + SLOGAN_X - NAME_X
    stacked = [text_path(medium, line, stacked_slogan_x, SLOGAN_BASELINE + STACKED_LINE_GAP * i, STACKED_SLOGAN_SIZE,
                         STACKED_SLOGAN_TRACKING) for i, line in enumerate(SLOGAN_LINES)]
    name = f'<path fill="currentColor" d="{name_d}"/>'
    header_name_d, header_end = text_path(bold, args.name, HEADER_NAME_X, NAME_BASELINE, NAME_SIZE, NAME_TRACKING)
    # Stacked: a name longer than the default would widen the logo and shrink the slogan
    # below 12 px on a phone; such a name is drawn smaller, to the default name's width.
    stacked_name_d, stacked_end = header_name_d, header_end
    lines_end = max(end for _, end in stacked)
    widest = max(lines_end, text_path(bold, NAME, HEADER_NAME_X, NAME_BASELINE, NAME_SIZE, NAME_TRACKING)[1])
    if header_end > widest:
        size = NAME_SIZE * (widest - HEADER_NAME_X) / (header_end - HEADER_NAME_X)
        stacked_name_d, stacked_end = text_path(bold, args.name, HEADER_NAME_X, NAME_BASELINE, size, NAME_TRACKING * size / NAME_SIZE)
    cap_mid = NAME_BASELINE - bold.cap_height() * NAME_SIZE / bold.units_per_em / 2
    header_dy = cap_mid - SHIELD_CENTER_Y * HEADER_SHIELD_SCALE
    header_top = SHIELD_BOX[1] * HEADER_SHIELD_SCALE + header_dy
    header_height = SHIELD_BOX[3] * HEADER_SHIELD_SCALE
    cap_top = NAME_BASELINE - bold.cap_height() * NAME_SIZE / bold.units_per_em
    stacked_mid = (cap_top + SLOGAN_BASELINE + STACKED_LINE_GAP * (len(SLOGAN_LINES) - 1)) / 2
    stacked_dy = stacked_mid - SHIELD_CENTER_Y * HEADER_SHIELD_SCALE
    stacked_top = SHIELD_BOX[1] * HEADER_SHIELD_SCALE + stacked_dy
    sx, sy, sw, sh = SHIELD_BOX
    margin = 12

    files = {
        "logo.svg": ((sx, sy, max(name_end, slogan_end) + margin - sx, sh),
                              f'{shield(args.source, "logo")}\n  {name}\n  <path fill="currentColor" d="{slogan_d}"/>'),
        "logo-stacked.svg": ((0, stacked_top, max(stacked_end, lines_end) + margin, header_height),
                                      f'<g transform="translate(0 {stacked_dy:.1f}) scale({HEADER_SHIELD_SCALE})">\n  '
                                      f'{shield(args.source, "stacked")}\n  </g>\n  <path fill="currentColor" d="{stacked_name_d}"/>\n  '
                                      + "\n  ".join(f'<path fill="currentColor" d="{d}"/>' for d, _ in stacked)),
        "header.svg": ((0, header_top, header_end + margin, header_height),
                                f'<g transform="translate(0 {header_dy:.1f}) scale({HEADER_SHIELD_SCALE})">\n  '
                                f'{shield(args.source, "header")}\n  </g>\n  <path fill="currentColor" d="{header_name_d}"/>'),
        "mark.svg": ((sx - (sh - sw) / 2, sy, sh, sh), shield(args.source, "mark")),
    }
    if args.name != NAME:
        del files["mark.svg"]  # the shield alone does not change with the name
    for suffix, (view_box, content) in files.items():
        file = out / f"{args.file_prefix}-{suffix}"
        file.write_text(svg(view_box, content, args.name), encoding="utf-8")
        print(f"wrote {file}")


if __name__ == "__main__":
    main()
