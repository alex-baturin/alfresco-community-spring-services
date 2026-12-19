package pro.abgrid.alfresco.integration;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import pro.abgrid.alfresco.exception.AlfrescoApiException;
import pro.abgrid.alfresco.model.search.SearchCriteria;
import pro.abgrid.alfresco.model.search.SearchResultPage;
import pro.abgrid.alfresco.service.search.AlfrescoSearchService;

import static org.assertj.core.api.Assertions.assertThat;

/** Live capability probe for searchAfterToken: may be unavailable in Community Edition. */
@SpringBootTest(classes = AlfrescoCursor26_3IntegrationTest.TestApp.class)
class AlfrescoCursor26_3IntegrationTest extends AlfrescoIntegrationTestBase {

    @Autowired AlfrescoSearchService search;

    @Test
    void searchAfterTokenFetchesTwoDistinctPagesWhenSupported() {
        // Small pages against existing folders; never create or modify repository data.
        SearchCriteria firstRequest = new SearchCriteria().nodeType("cm:folder").size(1).searchAfter("");
        assertThat(search.request(firstRequest).getPaging().getSkipCount()).isNull();

        SearchResultPage first;
        try {
            first = search.find(firstRequest);
        } catch (AlfrescoApiException e) {
            // HTTP errors remain visible, rather than being reported as green tests.
            throw new AssertionError("Live cursor search rejected by Alfresco: HTTP "
                    + e.getStatus().value() + "; response=" + e.getResponseBody()
                    + ". This may be an Enterprise-only feature.", e);
        }

        assertThat(first.entries()).as("Search API first page").isNotEmpty();
        String nextToken = first.nextSearchAfterToken();
        System.out.println("[ACS 26.3] Cursor probe: hasMore=" + first.hasMoreItems()
                + ", nextSearchAfterToken=" + (nextToken == null ? "<absent>" : "<present>"));

        // An absent token is an observed server capability limitation, not a client failure.
        // Keep this test visibly SKIPPED (rather than passing) unless cursor support is proven.
        if (!first.hasNextSearchAfterToken()) {
            String reason = first.hasMoreItems()
                    ? "ACS returned hasMoreItems=true but no nextSearchAfterToken: "
                      + "cursor paging is not advertised by this Community instance"
                    : "ACS returned no nextSearchAfterToken and no additional results: "
                      + "cursor paging cannot be verified with the available data";
            System.out.println("[ACS 26.3] Cursor capability: UNVERIFIED/UNAVAILABLE; " + reason);
            Assumptions.abort(reason);
        }
        System.out.println("[ACS 26.3] Cursor capability: TOKEN_AVAILABLE; validating continuation");

        SearchCriteria secondRequest = new SearchCriteria().nodeType("cm:folder")
                .size(1).searchAfter(nextToken);
        assertThat(search.request(secondRequest).getPaging().getSkipCount()).isNull();
        SearchResultPage second = search.find(secondRequest);
        assertThat(second.entries()).as("Second cursor page").isNotEmpty();
        assertThat(second.entries().getFirst().id())
                .as("Second page must not repeat the first folder")
                .isNotEqualTo(first.entries().getFirst().id());
        System.out.println("[ACS 26.3] Cursor search: two distinct pages fetched successfully");
    }

    @SpringBootApplication
    @ComponentScan(basePackages = "pro.abgrid.alfresco")
    static class TestApp {}
}
