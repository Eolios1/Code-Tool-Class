package core.function;

import org.apache.commons.lang.StringUtils;
import org.javatuples.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public interface OE {
    static <T> T Run(Supplier<T> func)
    {
        return func.get();
    }

    static <T> List<T> CL(List<T>... ll)
    {
        List<T> list = new ArrayList<>();
        for(List<T> l : ll){
            list.addAll(l);
        }
        return list;
    }

    static <T,R> FunctionWithException<T,R> WF(FunctionWithException<T,R> f){
        return f;
    }

    static <T,R> Map<R,List<T>> GroupBy(Stream<T> list, Function<T,R> f1)
    {
        return list.collect(Collectors.groupingBy(f1));
    }

    static <T,R> Map<R,List<T>> GroupBy(List<T> list, Function<T,R> f1)
    {
        return GroupBy(list.stream(),f1);
    }

    static <T,R> List<Pair<R,List<T>>> GroupBy2L(List<T> list, Function<T,R> f1)
    {
        return M2List(GroupBy(list,f1));
    }

    static <T,R1,R2> Map<Pair<R1,R2>, List<T>> GroupBy(Stream<T> list, Function<T,R1> f1, Function<T,R2> f2)
    {
        return list.collect(Collectors.groupingBy(it->Pair.with(f1.apply(it),f2.apply(it))));
    }

    static <T,R1,R2> Map<Pair<R1,R2>, List<T>> GroupBy(List<T> list, Function<T,R1> f1, Function<T,R2> f2)
    {
        return GroupBy(list.stream(), f1, f2);
    }

    static <T,R1,R2> List<Pair<Pair<R1,R2>, List<T>>> GroupBy2L(List<T> list, Function<T,R1> f1, Function<T,R2> f2)
    {
        return M2List(GroupBy(list,f1,f2));
    }

    static <T,R1,R2,R3> Map<Triplet<R1,R2,R3>, List<T>> GroupBy(Stream<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3)
    {
        return list.collect(Collectors.groupingBy(it->Triplet.with(f1.apply(it),f2.apply(it), f3.apply(it))));
    }

    static <T,R1,R2,R3> Map<Triplet<R1,R2,R3>, List<T>> GroupBy(List<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3)
    {
        return GroupBy(list.stream(),f1,f2,f3);
    }

    static <T,R1,R2,R3> List<Pair<Triplet<R1,R2,R3>, List<T>>> GroupBy2L(List<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3)
    {
        return M2List(GroupBy(list,f1,f2,f3));
    }

    static <T,R1,R2,R3,R4> Map<Quartet<R1,R2,R3,R4>, List<T>> GroupBy(Stream<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4)
    {
        return list.collect(Collectors.groupingBy(it->Quartet.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it))));
    }

    static <T,R1,R2,R3,R4> Map<Quartet<R1,R2,R3,R4>, List<T>> GroupBy(List<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4);
    }

    static <T,R1,R2,R3,R4> List<Pair<Quartet<R1,R2,R3,R4>, List<T>>> GroupBy2L(List<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4)
    {
        return M2List(GroupBy(list,f1,f2,f3,f4));
    }

    static <T,R1,R2,R3,R4,R5> Map<Quintet<R1,R2,R3,R4,R5>, List<T>> GroupBy(Stream<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5)
    {
        return list.collect(Collectors.groupingBy(it->Quintet.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5> Map<Quintet<R1,R2,R3,R4,R5>, List<T>> GroupBy(List<T> list, Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5);
    }

    static <T,R1,R2,R3,R4,R5,R6> Map<Sextet<R1,R2,R3,R4,R5,R6>, List<T>> GroupBy(Stream<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6)
    {
        return list.collect(Collectors.groupingBy(it->Sextet.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it),f6.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5,R6> Map<Sextet<R1,R2,R3,R4,R5,R6>, List<T>> GroupBy(List<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5,f6);
    }

    static <T,R1,R2,R3,R4,R5,R6,R7> Map<Septet<R1,R2,R3,R4,R5,R6,R7>, List<T>> GroupBy(Stream<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6,Function<T,R7> f7)
    {
        return list.collect(Collectors.groupingBy(it->Septet.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it),f6.apply(it),f7.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5,R6,R7> Map<Septet<R1,R2,R3,R4,R5,R6,R7>, List<T>> GroupBy(List<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6,Function<T,R7> f7)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5,f6,f7);
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8> Map<Octet<R1,R2,R3,R4,R5,R6,R7,R8>, List<T>> GroupBy(Stream<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8)
    {
        return list.collect(Collectors.groupingBy(it->Octet.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it),f6.apply(it),f7.apply(it),f8.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8> Map<Octet<R1,R2,R3,R4,R5,R6,R7,R8>, List<T>> GroupBy(List<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5,f6,f7,f8);
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8,R9> Map<Ennead<R1,R2,R3,R4,R5,R6,R7,R8,R9>, List<T>> GroupBy(Stream<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8, Function<T,R9> f9)
    {
        return list.collect(Collectors.groupingBy(it->Ennead.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it),f6.apply(it),f7.apply(it),f8.apply(it),f9.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8,R9> Map<Ennead<R1,R2,R3,R4,R5,R6,R7,R8,R9>, List<T>> GroupBy(List<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5,Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8, Function<T,R9> f9)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5,f6,f7,f8,f9);
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8,R9,R10> Map<Decade<R1,R2,R3,R4,R5,R6,R7,R8,R9,R10>, List<T>> GroupBy(Stream<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5, Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8, Function<T,R9> f9, Function<T, R10> f10)
    {
        return list.collect(Collectors.groupingBy(it->Decade.with(f1.apply(it),f2.apply(it), f3.apply(it),f4.apply(it), f5.apply(it),f6.apply(it),f7.apply(it),f8.apply(it),f9.apply(it),f10.apply(it))));
    }

    static <T,R1,R2,R3,R4,R5,R6,R7,R8,R9,R10> Map<Decade<R1,R2,R3,R4,R5,R6,R7,R8,R9,R10>, List<T>> GroupBy(List<T> list,Function<T,R1> f1, Function<T,R2> f2, Function<T,R3> f3, Function<T,R4> f4, Function<T,R5> f5, Function<T,R6> f6, Function<T,R7> f7, Function<T,R8> f8, Function<T,R9> f9, Function<T, R10> f10)
    {
        return GroupBy(list.stream(),f1,f2,f3,f4,f5,f6,f7,f8,f9,f10);
    }

    static <T,U> Stream<Pair<T,U>> Join(List<T> la, List<U> lb, BiFunction<T,U,Boolean> func)
    {
        return la.stream().flatMap(i->lb.stream().map(j->Pair.with(i,j))).filter(it->func.apply(it.getValue0(),it.getValue1()));
    }

    static <T,U> Stream<Pair<T,U>> LeftJoin(List<T> la, List<U> lb, BiFunction<T,U,Boolean> func)
    {
        return la.stream().flatMap(a->{
            List<Pair<T,U>> bs = lb.stream().filter(b->func.apply(a,b)).map(b->Pair.with(a,b)).collect(Collectors.toList());
            if(bs.size()<=0) return Stream.of(Pair.with(a,null));
            return bs.stream();
        });
    }

    static <T,U,K> List<Triplet<K,T,U>> FullJoin(List<T> la, List<U> lb, FunctionWithException<T,K> funca,FunctionWithException<U,K> funcb)
    {
        List<Pair<K,T>> lka = la.stream().map(it->Pair.with(funca.apply(it),it)).collect(Collectors.toList());
        List<Pair<K,U>> lkb = lb.stream().map(it->Pair.with(funcb.apply(it),it)).collect(Collectors.toList());

        List<Triplet<K,T,U>> ds = LeftJoin(lka,lkb,(a,b)->Optional.ofNullable(a.getValue0()).map(v->v.equals(b.getValue0())).orElse(false))
                .map(it->{
                    return Triplet.with(
                            it.getValue0().getValue0(),
                            it.getValue0().getValue1(),
                            Optional.ofNullable(it.getValue1()).map(v->v.getValue1()).orElse(null)
                    );
                })
                .collect(Collectors.toList());

        List<Triplet<K, T, U>> dsr = lkb.stream().filter(it -> {
            return ds.stream().filter(v -> v.getValue0().equals(it.getValue0()))
                    .findFirst().map(v -> false).orElse(true);
        }).map(it -> Triplet.with(it.getValue0(), (T) null, it.getValue1())).collect(Collectors.toList());

        ds.addAll(dsr);
        return ds;
    }

    static <T,K> List<Triplet<K,T,T>> FullJoin(List<T> la, List<T> lb, FunctionWithException<T,K> func)
    {
        return FullJoin(la,lb,func,func);
    }

    static <T,U> Stream<Pair<T,U>> LeftJoinOne(List<T> la, List<U> lb, BiFunction<T,U,Boolean> func)
    {
        return la.stream().map(a->{
            U fb = lb.stream().filter(b->func.apply(a,b)).findFirst().orElse(null);
            return Pair.with(a,fb);
        });
    }

    static <T,U> Stream<Pair<T,U>> JoinOne(List<T> la, List<U> lb, BiFunction<T,U,Boolean> func)
    {
        return la.stream().map(a->{
            U fb = lb.stream().filter(b->func.apply(a,b)).findFirst().orElse(null);
            if(fb==null) return null;
            return Pair.with(a,fb);
        }).filter(it->it!=null);
    }

    static <T,U> Stream<Pair<T,U>> RightJoin(List<T> la, List<U> lb, BiFunction<T,U,Boolean> func)
    {
        return LeftJoin(lb,la,(b,a)->func.apply(a,b)).map(it->Pair.with(it.getValue1(),it.getValue0()));
    }

    static <T> Integer Sum(List<T> la, Function<T,Integer> func)
    {
        return la.stream().map(func).reduce(0,(acc,it)->acc+it);
    }

    static <T> Long Suml(List<T> la, Function<T,Long> func)
    {
        return la.stream().map(func).reduce(0L,(acc,it)->acc+it);
    }

    static <T> Double Sumd(List<T> la, Function<T, Double> func)
    {
        return la.stream().map(func).reduce(0.0,(acc,it)->acc+it);
    }

    static <T> BigDecimal Sumbd(List<T> la, Function<T, BigDecimal> func)
    {
        return la.stream().map(func).reduce(new BigDecimal(0),(acc,it)->acc.add(it));
    }

    static <T,U> Stream<U> imap(List<T>l, BiFunction<Integer,T,U> func)
    {
        Integer size = l.size();
        return IntStream.range(0,size).mapToObj(i->func.apply(i,l.get(i)));
    }

    static <T,U> Stream<Pair<Integer,T>> imap(List<T>l)
    {
        Integer size = l.size();
        return IntStream.range(0,size).mapToObj(i->Pair.with(i,l.get(i)));
    }

    static <T> void iforeach(List<T>l, BiFunction<Integer,T,Integer> func)
    {
        Integer size = l.size();
        IntStream.range(0,size).mapToObj(i->func.apply(i,l.get(i))).collect(Collectors.toList());
        return;
    }

    static <T1,T2> List<Pair<T1,T2>> M2List(Map<T1,T2> map)
    {
        return map.entrySet().stream().map(it->Pair.with(it.getKey(),it.getValue())).collect(Collectors.toList());
    }

    static <T> Integer Min(List<T> list, Function<T,Integer> func)
    {
        return list.stream().map(func).sorted().findFirst().orElseThrow(()->new RuntimeException("求最小值，但列表为空"));
    }

    static <T> List<String> Except(List<T> list, List<String> all, Function<T,String> func)
    {
        if(list==null) throw new RuntimeException("Except list不能为空");
        if(all==null) throw new RuntimeException("Except all不能为空");
        if(func==null) throw new RuntimeException("Except func不能为空");

        List<String> es = list.stream().map(func).distinct().collect(Collectors.toList());
        return all.stream().filter(it->!es.contains(it)).collect(Collectors.toList());
    }

    static List<String> NotBlankSL(List<String> list)
    {
        return list.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
    }

    static List<String> NotBlankSL(String... list)
    {
        return Arrays.stream(list).filter(StringUtils::isNotBlank).collect(Collectors.toList());
    }

    static String ND(String value)
    {
        if(StringUtils.isBlank(value)) return "";
        return value;
    }

    static Integer ND(Integer value, Integer defaultv)
    {
        if(value==null) return defaultv;
        return value;
    }

    static Integer ND(Integer value)
    {
        return ND(value, 0);
    }

    static Map<String,Object> SMap(Pair<String,Object>...pairs)
    {
        HashMap<String, Object> map = new HashMap<>();
        for (Pair<String,Object> p: pairs){
            map.put(p.getValue0(), p.getValue1());
        }
        return map;
    }

    static Map<String,String> SSMap(Pair<String,String>...pairs)
    {
        HashMap<String, String> map = new HashMap<>();
        for (Pair<String,String> p: pairs){
            map.put(p.getValue0(), p.getValue1());
        }
        return map;
    }

    static <T> OX<T> W(T v){
        return OX.of(v);
    }

    class OX <T>{
        private T value;
        private OX(T value) {
            this.value = value;
        }

        public static <R> OX<R> of(R value){
            return new OX<>(value);
        }

        public <R> OX<R> let(FunctionWithException<T,R> func){
            return OX.of(func.apply(value));
        }

        public <R> R vlet(Function<T,R> func){
            return func.apply(value);
        }

        public void run(ConsumerWithException<T> action){
            action.accept(value);
        }

        public OX<T> apply(ConsumerWithException<T> action){
            action.accept(value);
            return this;
        }

        public T vapply(ConsumerWithException<T> action){
            action.accept(value);
            return value;
        }

        public T get(){ return value; }
    }
}
