package core.util;

import core.function.OE;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.SneakyThrows;
import org.javatuples.Pair;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class JsonT {

    private ObjectMapper mapper;

    public JsonT(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @SneakyThrows
    public String ToJsonString(Object o){
        return mapper.writeValueAsString(o);
    }

    @SneakyThrows
    public <T> List<T> ToObjects(String json, Class<T>cz) {
        JavaType javaType = mapper.getTypeFactory().constructParametricType(List.class, cz);
        return mapper.readValue(json, javaType);
    }

    public Node asNode(Object o) {
        return new Node(mapper.valueToTree(o));
    }

    @SneakyThrows
    public Node asNode(String json) {
        return new Node(mapper.readValue(json, ObjectNode.class));
    }

    @SneakyThrows
    public Node asNode(byte[] json) {
        return new Node(mapper.readValue(json, ObjectNode.class));
    }

    public Node asNode(ObjectNode node){
        return new Node(node);
    }

    public class Node{
        private ObjectNode node;

        private Node(ObjectNode node)
        {
            this.node = node;
        }

        public ObjectNode get(){ return node;}

        @SneakyThrows
        public String ToJsonString() {
            return mapper.writeValueAsString(node);
        }

        public <T> T ToObject(Class<T>cz){
            return mapper.convertValue(node,cz);
        }

        @SuppressWarnings("unchecked")
        public <T> T ToObject(TypeReference<?> cz){
            return (T) mapper.convertValue(node,cz);
        }

        public <T>List<T> ToObjects(String key,Class<T>cz){
            JavaType javaType = mapper.getTypeFactory().constructParametricType(List.class, cz);
            return Optional.ofNullable(node.get(key))
                    .map(it->mapper.<List<T>>convertValue(it,javaType))
                    .orElse(Arrays.asList());
        }

        public Node remove(String... keys){
            Arrays.stream(keys).forEach(it->node.remove(it));
            return this;
        }

        @SafeVarargs
        public final Node rename(Pair<String,String>... keys){
            Arrays.stream(keys).filter(it->node.has(it.getValue0())).forEach(it->{
                node.set(it.getValue1(),node.remove(it.getValue0()));
            });
            return this;
        }

        public Node o2s(String... keys){
            Arrays.stream(keys).filter(it->node.hasNonNull(it)).forEach(it->{
                node.put(it,node.get(it).toString());
            });
            return this;
        }

        public Node s2o(String... keys){
            Arrays.stream(keys).filter(it->node.hasNonNull(it)).forEach(it->{
                JsonNode n = node.get(it);
                if(n.isTextual()){
                    try {
                        node.set(it,mapper.readValue(n.asText(), JsonNode.class));
                    } catch (IOException e) { }
                }
            });
            return this;
        }

        public Node unpackChild(String key){
            JsonNode n=node.remove(key);
            if(n!=null){
                n.fields().forEachRemaining(it->node.set(it.getKey(),it.getValue()));
            }
            return this;
        }

        public Node packChildren(String newKey,String... keys){
            ObjectNode n=mapper.createObjectNode();
            Arrays.stream(keys).filter(it->node.has(it))
                    .forEach(it->n.set(it,node.remove(it)));
            node.set(newKey,n);
            return this;
        }

        public Optional<Node> pluck(String... keys){
            return Arrays.stream(keys).reduce(Optional.of(node),(n,key)->n.map(it->OE.W(it.get(key)).vlet(j->{
                if(j instanceof ObjectNode) return (ObjectNode)j;
                it.set(key, NullNode.instance);
                return null;
            })),(a,b)->a)
            .map(it->new Node(it));
        }

        public Node j2a(String... keys){
            Arrays.stream(keys).forEach(k->{
                Optional.ofNullable(node.get(k)).map(n -> {
                    if(n instanceof ArrayNode) return null;
                    return mapper.createArrayNode().add(n);
                }).ifPresent(n->node.set(k,n));
            });
            return this;
        }

        public Node a2j(String... keys){
            Arrays.stream(keys).forEach(k->{
                Optional.ofNullable(node.get(k)).map(n -> {
                    if(!(n instanceof ArrayNode)) return null;
                    return Optional.ofNullable(((ArrayNode)n).get(0)).orElse(NullNode.instance);
                }).ifPresent(n->node.set(k,n));
            });
            return this;
        }

        public Node a2j(Function<JsonNode,String>key, Function<JsonNode, JsonNode> value, String akey, String... pluck) {
            this.pluck(pluck).ifPresent(it->{
                ObjectNode tag = it.get();
                JsonNode n = tag.get(akey);
                if(!(n instanceof ArrayNode)) return;

                ArrayNode ns = (ArrayNode)n;
                tag.set(akey, OE.W(mapper.createObjectNode()).vapply(o->{
                    for (int i=0;i<ns.size();i++) {
                        JsonNode ni = ns.get(i);
                        String k = key.apply(ni);
                        JsonNode v = value.apply(ni);
                        if(k!=null && v!=null){
                            o.set(k,v);
                        }
                    }
                }));
            });
            return this;
        }
    }

    public static Function<JsonNode,String> ajkeyFromMap(Function<JsonNode,String>key, Map<String,String> km){
        return n-> Optional.of(n).map(it->key.apply(n)).map(k->km.get(k)).orElse(null);
    }
}
