import { SearchPage } from "../../features/movies/search-page";
import { parsePageSearchParam } from "../../utils/page-search-param";

export default async function Search({ searchParams }: PageProps<"/search">) {
  const { query: rawQuery, page: rawPage } = await searchParams;
  const query = typeof rawQuery === "string" ? rawQuery : undefined;
  const page = parsePageSearchParam(rawPage);
  const apiPage = Math.ceil((page ?? 1) / 2);
  return <SearchPage key={`${query ?? ""}:${apiPage}`} query={query} page={page} />;
}
