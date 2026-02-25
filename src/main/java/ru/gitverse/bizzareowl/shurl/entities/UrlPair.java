package ru.gitverse.bizzareowl.shurl.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.ZonedDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "url_pair")
public class UrlPair {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(sequenceName = "short_url_id_seq", initialValue = 1000,  allocationSize = 1)
    private Integer id;

    @Basic(optional = false)
    @Column(name = "initial_url")
    private String initialUrl;

    @Basic(optional = false)
    @Column(name = "short_url")
    private String shortUrl;

    @Column(unique = true)
    private String alias;

    private Integer ttl;

    @Basic(optional = false)
    @Column(name = "generation_time", nullable = false)
    private ZonedDateTime generationTime;

}
