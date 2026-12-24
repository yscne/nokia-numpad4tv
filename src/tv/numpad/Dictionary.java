package tv.numpad;
import java.util.*;
import java.io.*;

final class Dictionary {
    static final String[] keys={" 0",".,?!@-_:/1","abc2","def3","ghi4","jkl5","mno6","pqrs7","tuv8","wxyz9"};
    private final TreeMap<String,List<String>> words=new TreeMap<>();
    Dictionary(InputStream stream) throws IOException {
        for(String w:"a i an am in is it to be of on no my me and the you tv live new home good how for hello world movie movies show shows series music youtube netflix disney prime video news sports football kids watch search android google streaming action comedy drama horror star wars game games love hd free".split(" ")) add(w);
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,"UTF-8"))){
            String w;
            while((w=reader.readLine())!=null) add(w);
        }
    }
    void add(String w){
        StringBuilder code=new StringBuilder();
        for(char c:w.toCharArray()) code.append("22233344455566677778889999".charAt(c-'a'));
        String k=code.toString();
        List<String> list=words.get(k);
        if(list==null) words.put(k,list=new ArrayList<>());
        if(!list.contains(w)) list.add(w);
    }
    List<String> match(String code){
        List<String> exact=words.get(code);
        if(exact!=null)return exact;
        String next=words.ceilingKey(code);
        if(next!=null && next.startsWith(code))return Collections.singletonList(words.get(next).get(0).substring(0,code.length()));
        return Collections.singletonList(code);
    }
}
