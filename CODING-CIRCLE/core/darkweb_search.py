from html.parser import HTMLParser
from urllib.parse import urlparse, parse_qs, unquote


class AhmiaParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.results = []
        self.in_result = False
        self.in_title = False
        self.in_description = False
        self.in_cite = False
        self.current = {}

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)

        if tag == "li" and "result" in attrs.get("class", "").split():
            self.in_result = True
            self.current = {"title": "", "description": "", "url": "", "host": ""}

        elif self.in_result and tag == "a":
            href = attrs.get("href", "")
            query = parse_qs(urlparse(href).query)
            redirect_url = query.get("redirect_url", [""])[0]
            if redirect_url:
                self.current["url"] = unquote(redirect_url)

            self.in_title = True

        elif self.in_result and tag == "p":
            self.in_description = True

        elif self.in_result and tag == "cite":
            self.in_cite = True

    def handle_data(self, data):
        if self.in_title:
            self.current["title"] += data.strip() + " "
        elif self.in_description:
            self.current["description"] += data.strip() + " "
        elif self.in_cite:
            self.current["host"] += data.strip()

    def handle_endtag(self, tag):
        if tag == "a":
            self.in_title = False
        elif tag == "p":
            self.in_description = False
        elif tag == "cite":
            self.in_cite = False
        elif tag == "li" and self.in_result:
            if self.current.get("url", "").startswith(("http://", "https://")):
                self.current["title"] = self.current["title"].strip()
                self.current["description"] = self.current["description"].strip()
                self.results.append(self.current)
            self.current = {}
            self.in_result = False


def parse_ahmia_html(html):
    parser = AhmiaParser()
    parser.feed(html)
    return parser.results


def ahmia_search(query, limit=10, proxy="127.0.0.1:9050"):
    """Search Ahmia through the local Tor SOCKS proxy."""
    import subprocess

    if not query or not query.strip():
        return []

    command = [
        "curl", "--socks5-hostname", proxy,
        "-fsSL", "-G",
        "--data-urlencode", f"q={query.strip()}",
        "--data-urlencode", "cdafcb=6b224b",
        "https://ahmia.fi/search/",
    ]

    response = subprocess.run(
        command,
        capture_output=True,
        text=True,
        timeout=90,
        check=True,
    )

    results = parse_ahmia_html(response.stdout)
    onion_results = [
        item for item in results
        if ".onion" in item.get("url", "").lower()
    ]
    return onion_results[:max(1, min(int(limit), 20))]
