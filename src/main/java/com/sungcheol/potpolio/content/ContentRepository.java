package com.sungcheol.potpolio.content;

import static com.sungcheol.potpolio.content.ContentModels.*;
import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ContentRepository {
    private final JdbcTemplate jdbc;
    private final StorageService storage;
    private final PdfCompressionService pdfCompression;
    public ContentRepository(JdbcTemplate jdbc, StorageService storage, PdfCompressionService pdfCompression) {
        this.jdbc = jdbc; this.storage = storage; this.pdfCompression = pdfCompression;
    }

    @Transactional(readOnly=true)
    public List<Post> list() {
        Map<UUID,List<Link>> links=new HashMap<>();
        Map<UUID,List<Media>> images=new HashMap<>();
        jdbc.query("SELECT post_id,label,url FROM portfolio.post_links ORDER BY position", (org.springframework.jdbc.core.RowCallbackHandler) rs -> {
            links.computeIfAbsent(rs.getObject("post_id",UUID.class), key -> new ArrayList<>()).add(new Link(rs.getString("label"),rs.getString("url")));
        });
        jdbc.query("SELECT p.post_id,m.*,1 AS usage_count FROM portfolio.post_images p JOIN portfolio.media m ON m.id=p.media_id ORDER BY p.position", (org.springframework.jdbc.core.RowCallbackHandler) rs -> {
            images.computeIfAbsent(rs.getObject("post_id",UUID.class), key -> new ArrayList<>()).add(mapMedia(rs,0));
        });
        return jdbc.query("SELECT * FROM portfolio.posts ORDER BY sort_date DESC, created_at DESC, id", (rs,row) -> {
            UUID id=rs.getObject("id",UUID.class);
            return mapPost(rs,links.getOrDefault(id,List.of()),images.getOrDefault(id,List.of()));
        });
    }
    @Transactional(readOnly=true)
    public Post get(UUID id) {
        return jdbc.query("SELECT * FROM portfolio.posts WHERE id=?", this::mapPost, id).stream().findFirst().orElseThrow(ContentException::missing);
    }
    private Post mapPost(ResultSet rs, int row) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        List<Link> links = jdbc.query("SELECT label,url FROM portfolio.post_links WHERE post_id=? ORDER BY position", (r,n)-> new Link(r.getString(1),r.getString(2)), id);
        List<Media> images = jdbc.query("SELECT m.*, 1 AS usage_count FROM portfolio.media m JOIN portfolio.post_images p ON m.id=p.media_id WHERE p.post_id=? ORDER BY p.position", this::mapMedia, id);
        return mapPost(rs,links,images);
    }
    private Post mapPost(ResultSet rs,List<Link> links,List<Media> images) throws SQLException {
        UUID id=rs.getObject("id",UUID.class);
        return new Post(id, rs.getString("section"),rs.getString("title"),rs.getString("subtitle"),rs.getString("summary"),rs.getString("body"),
                rs.getString("period"),rs.getDate("sort_date").toLocalDate(),rs.getBoolean("in_progress"), links, images,
                rs.getLong("version"),rs.getTimestamp("created_at").toInstant(),rs.getTimestamp("updated_at").toInstant());
    }
    @Transactional
    public Post create(PostInput input) {
        validate(input);
        UUID id = UUID.randomUUID(); Instant now = Instant.now();
        jdbc.update("INSERT INTO portfolio.posts(id,section,title,subtitle,summary,body,period,sort_date,in_progress,version,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?,?,0,?,?)",
                id,input.section(),input.title().trim(),input.subtitle().trim(),input.summary().trim(),input.body().trim(),input.period().trim(),input.sortDate(),input.inProgress(),java.sql.Timestamp.from(now),java.sql.Timestamp.from(now));
        saveAssociations(id,input);
        return get(id);
    }
    @Transactional
    public Post update(UUID id, PostInput input) {
        validate(input);
        int changed = jdbc.update("UPDATE portfolio.posts SET section=?,title=?,subtitle=?,summary=?,body=?,period=?,sort_date=?,in_progress=?,version=version+1,updated_at=? WHERE id=? AND version=?",
                input.section(),input.title().trim(),input.subtitle().trim(),input.summary().trim(),input.body().trim(),input.period().trim(),input.sortDate(),input.inProgress(),java.sql.Timestamp.from(Instant.now()),id,input.version());
        if (changed == 0) { get(id); throw ContentException.conflict(); }
        jdbc.update("DELETE FROM portfolio.post_links WHERE post_id=?",id);
        jdbc.update("DELETE FROM portfolio.post_images WHERE post_id=?",id);
        saveAssociations(id,input);
        return get(id);
    }
    @Transactional
    public void delete(UUID id, long version) {
        if (jdbc.update("DELETE FROM portfolio.posts WHERE id=? AND version=?",id,version)==0) { get(id); throw ContentException.conflict(); }
    }
    private void validate(PostInput input) {
        for (Link link : input.links()) {
            try {
                URI uri=URI.create(link.url()); String scheme=uri.getScheme();
                boolean web=("https".equals(scheme)||"http".equals(scheme)) && uri.getHost()!=null && uri.getUserInfo()==null;
                boolean contact=("mailto".equals(scheme)||"tel".equals(scheme)) && !uri.getSchemeSpecificPart().isBlank();
                if (!web && !contact) throw ContentException.invalid("링크는 http, https, mailto, tel 주소만 입력할 수 있습니다.");
            } catch (IllegalArgumentException exception) { throw ContentException.invalid("링크 주소를 확인해 주세요."); }
        }
        if(input.imageIds().stream().distinct().count()!=input.imageIds().size()) throw ContentException.invalid("같은 파일을 중복 첨부할 수 없습니다.");
    }
    private void saveAssociations(UUID id, PostInput input) {
        // Lock media in a consistent order so a concurrent deletion cannot detach a save.
        for(UUID imageId : input.imageIds().stream().sorted().toList()) {
            if(jdbc.queryForList("SELECT id FROM portfolio.media WHERE id=? FOR UPDATE",UUID.class,imageId).isEmpty()) throw ContentException.invalid("첨부할 파일을 찾을 수 없습니다.");
        }
        for(int i=0;i<input.links().size();i++) {
            Link link=input.links().get(i);
            jdbc.update("INSERT INTO portfolio.post_links(post_id,position,label,url) VALUES(?,?,?,?)",id,i,link.label().trim(),link.url().trim());
        }
        for(int i=0;i<input.imageIds().size();i++) jdbc.update("INSERT INTO portfolio.post_images(post_id,position,media_id) VALUES(?,?,?)",id,i,input.imageIds().get(i));
    }
    public List<Media> mediaList() {
        return jdbc.query("SELECT m.*, (SELECT count(*) FROM portfolio.post_images p WHERE p.media_id=m.id) AS usage_count FROM portfolio.media m ORDER BY m.created_at DESC",this::mapMedia);
    }
    private Media mapMedia(ResultSet rs,int row) throws SQLException {
        return new Media(rs.getObject("id",UUID.class),storage.publicUrl(rs.getString("path")),rs.getString("name"),rs.getString("content_type"),rs.getLong("size"),rs.getLong("usage_count"));
    }
    public Media addMedia(String name, byte[] bytes) {
        String type=storage.detectType(bytes);
        if (type.equals("application/pdf")) bytes = pdfCompression.compress(bytes);
        String extension=switch(type){case "image/jpeg"->"jpg";case "image/png"->"png";case "image/webp"->"webp";case "application/pdf"->"pdf";default->throw ContentException.invalid("지원하지 않는 파일 형식입니다.");};
        UUID id=UUID.randomUUID(); String path="posts/"+id+"."+extension;
        String safeName=(name==null?"첨부 파일":name).replaceAll("[\\p{Cntrl}]", "");
        if(safeName.length()>200) safeName=safeName.substring(safeName.length()-200);
        storage.upload(path,bytes,type);
        try {
            jdbc.update("INSERT INTO portfolio.media(id,path,name,content_type,size,created_at) VALUES(?,?,?,?,?,?)",id,path,safeName,type,bytes.length,java.sql.Timestamp.from(Instant.now()));
        } catch (RuntimeException exception) {
            try { storage.delete(path); } catch (RuntimeException cleanup) { exception.addSuppressed(cleanup); }
            throw exception;
        }
        return new Media(id,storage.publicUrl(path),safeName,type,bytes.length,0);
    }
    @Transactional
    public void deleteMedia(UUID id) {
        List<String> paths=jdbc.queryForList("SELECT path FROM portfolio.media WHERE id=? FOR UPDATE",String.class,id);
        if(paths.isEmpty()) throw ContentException.missing();
        if(jdbc.queryForObject("SELECT count(*) FROM portfolio.post_images WHERE media_id=?",Long.class,id)>0) throw ContentException.invalid("글에서 사용 중인 파일입니다. 먼저 글을 수정해 첨부를 해제해 주세요.");
        storage.delete(paths.getFirst());
        jdbc.update("DELETE FROM portfolio.media WHERE id=?",id);
    }
}
