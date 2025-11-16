package example.micronaut.lesson12.controller;

import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQL;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Controller that exposes GraphQL endpoint.
 *
 * GraphQL typically uses a single POST endpoint (/graphql)
 * that accepts queries and mutations.
 *
 * This controller also provides a simple GET endpoint for
 * testing and a GraphiQL UI endpoint.
 *
 * Endpoints:
 * - POST /graphql - Execute GraphQL queries/mutations
 * - GET /graphiql - GraphiQL IDE for testing (browser)
 */
@Slf4j
@Controller
public class GraphQLController {

    private final GraphQL graphQL;

    @Inject
    public GraphQLController(GraphQL graphQL) {
        this.graphQL = graphQL;
    }

    /**
     * Main GraphQL endpoint.
     *
     * Accepts a JSON body with:
     * - query: GraphQL query/mutation string
     * - variables: Optional variables (default: null)
     * - operationName: Optional operation name (for multiple operations)
     *
     * Example POST body:
     * {
     *   "query": "query { books { id title } }",
     *   "variables": null,
     *   "operationName": null
     * }
     */
    @Post(value = "/graphql", consumes = MediaType.APPLICATION_JSON, produces = MediaType.APPLICATION_JSON)
    public Map<String, Object> executeQuery(@Body GraphQLRequest request) {
        log.info("Executing GraphQL query: {}", request.getQuery());

        ExecutionInput executionInput = ExecutionInput.newExecutionInput()
                .query(request.getQuery())
                .variables(request.getVariables() != null ? request.getVariables() : Map.of())
                .operationName(request.getOperationName())
                .build();

        ExecutionResult executionResult = graphQL.execute(executionInput);

        Map<String, Object> response = executionResult.toSpecification();
        log.debug("GraphQL result: {}", response);

        return response;
    }

    /**
     * Simple GraphiQL IDE endpoint for browser testing.
     *
     * Access at: http://localhost:8080/graphiql
     *
     * This provides an interactive UI for exploring and testing
     * the GraphQL API.
     */
    @Get(value = "/graphiql", produces = MediaType.TEXT_HTML)
    public String graphiql() {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>GraphiQL</title>
                    <link rel="stylesheet" href="https://unpkg.com/graphiql@3/graphiql.min.css" />
                </head>
                <body style="margin: 0;">
                    <div id="graphiql" style="height: 100vh;"></div>

                    <script
                        crossorigin
                        src="https://unpkg.com/react@18/umd/react.production.min.js"
                    ></script>
                    <script
                        crossorigin
                        src="https://unpkg.com/react-dom@18/umd/react-dom.production.min.js"
                    ></script>
                    <script
                        crossorigin
                        src="https://unpkg.com/graphiql@3/graphiql.min.js"
                    ></script>

                    <script>
                        const root = ReactDOM.createRoot(document.getElementById('graphiql'));

                        const fetcher = GraphiQL.createFetcher({
                            url: '/graphql',
                        });

                        root.render(
                            React.createElement(GraphiQL, {
                                fetcher: fetcher,
                                defaultEditorToolsVisibility: true,
                            })
                        );
                    </script>
                </body>
                </html>
                """;
    }

    /**
     * Request object for GraphQL queries.
     */
    public static class GraphQLRequest {
        private String query;
        private Map<String, Object> variables;
        private String operationName;

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
        }

        public Map<String, Object> getVariables() {
            return variables;
        }

        public void setVariables(Map<String, Object> variables) {
            this.variables = variables;
        }

        public String getOperationName() {
            return operationName;
        }

        public void setOperationName(String operationName) {
            this.operationName = operationName;
        }
    }
}
